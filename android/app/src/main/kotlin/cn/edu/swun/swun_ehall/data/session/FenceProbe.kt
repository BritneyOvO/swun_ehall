package cn.edu.swun.swun_ehall.data.session

import cn.edu.swun.swun_ehall.data.fences.CampusFences
import cn.edu.swun.swun_ehall.data.geo.Geo
import cn.edu.swun.swun_ehall.data.http.KtkqClient
import cn.edu.swun.swun_ehall.data.http.RequestCancellation
import cn.edu.swun.swun_ehall.data.model.GeoFix
import cn.edu.swun.swun_ehall.data.model.Lesson
import cn.edu.swun.swun_ehall.data.model.SignActivity
import cn.edu.swun.swun_ehall.data.model.kWeekdayLabels
import org.json.JSONObject

/** Developer-mode server-side fence check helper for classroom check-in. */
internal object FenceProbe {
    fun selectTargets(
        slot: SignActivity?,
        ktkq: List<SignActivity>,
        schedule: List<Lesson>,
        ktkqWeekNum: Int,
    ): List<SignActivity> {
        if (slot != null && CampusFences.forRoom(slot.classroom) != null &&
            slot.teachClassId.isNotBlank() && slot.scheduleId.isNotBlank()
        ) {
            return listOf(slot)
        }
        val byFence = linkedMapOf<String, SignActivity>()
        fun keep(item: SignActivity) {
            if (item.teachClassId.isBlank() || item.scheduleId.isBlank()) return
            val fence = CampusFences.forRoom(item.classroom) ?: return
            byFence.putIfAbsent(fence.name, item)
        }
        ktkq.forEach { keep(it) }
        for (lesson in schedule) {
            val fence = CampusFences.forRoom(lesson.room) ?: continue
            if (fence.name in byFence) continue
            val donor = ktkq.firstOrNull {
                TeacherCache.normKc(it.course) == TeacherCache.normKc(lesson.name) &&
                    it.teachClassId.isNotBlank() && it.scheduleId.isNotBlank()
            } ?: continue
            keep(
                donor.copy(
                    classroom = lesson.room,
                    weekDay = lesson.weekday,
                    startNode = lesson.start,
                    endNode = lesson.end,
                    week = ktkqWeekNum,
                ),
            )
        }
        return byFence.values.toList()
    }

    fun probe(
        ktkqClient: KtkqClient,
        item: SignActivity,
        ktkqWeekNum: Int,
        mapFix: GeoFix?,
    ): String {
        val fence = CampusFences.forRoom(item.classroom) ?: return item.classroom
        val (lat, lng) = fence.randomInside()
        val week = item.week.takeIf { it > 0 } ?: ktkqWeekNum
        val day = if (item.weekDay in 1..7) item.weekDay else 1
        val activityId = item.activityId.takeIf { it.isNotBlank() && !it.contains("|") }.orEmpty()
        return try {
            fun checkAt(pointLat: Double, pointLng: Double) = ktkqClient.checkAllowSign(
                teachClassId = item.teachClassId,
                scheduleId = item.scheduleId,
                week = week,
                weekDay = day,
                startNode = item.startNode.coerceAtLeast(1),
                endNode = item.endNode.coerceAtLeast(item.startNode.coerceAtLeast(1)),
                activityId = activityId,
                lat = pointLat,
                lng = pointLng,
            )

            fun summary(r: JSONObject): String {
                val data = r.opt("data")
                val status = (data as? JSONObject)?.optString("status").orEmpty()
                val label = when (status) {
                    "IS_ALLOW" -> "在范围内"
                    "NOT_IN_SCOPE" -> "不在范围"
                    else -> "判定未知"
                }
                return "$label code=${r.opt("code")} msg=${r.optString("msg")} data=${data?.toString()?.take(300) ?: "null"}"
            }

            val raw = checkAt(lat, lng)
            val converted = Geo.wgs84ToGcj02(lat, lng)
            val shifted = checkAt(converted.first, converted.second)
            val deviceCheck = mapFix?.let { fix ->
                val wgs = Geo.gcj02ToWgs84(fix.latitude, fix.longitude)
                val amapResult = checkAt(fix.latitude, fix.longitude)
                val wgsResult = checkAt(wgs.first, wgs.second)
                "；高德原值 ${"%.6f".format(fix.latitude)}, ${"%.6f".format(fix.longitude)} ${summary(amapResult)}；反算WGS-84 ${"%.6f".format(wgs.first)}, ${"%.6f".format(wgs.second)} ${summary(wgsResult)}"
            }.orEmpty()
            val whenText = if (day in 1..7) kWeekdayLabels[day] else ""
            "${item.classroom} ${item.course} $whenText 围栏原值 ${"%.6f".format(lat)}, ${"%.6f".format(lng)} ${summary(raw)}；转GCJ-02 ${"%.6f".format(converted.first)}, ${"%.6f".format(converted.second)} ${summary(shifted)}$deviceCheck"
        } catch (e: Exception) {
            RequestCancellation.rethrowIfCancelled(e)
            "${item.classroom} 预检失败 ${e.message?.removePrefix("Exception: ").orEmpty()}"
        }
    }
}
