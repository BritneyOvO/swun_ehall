# 更新说明 | Changelog

## 1.3.0

### 更新内容

- 课表新增历史学期切换与周次速选面板，多学期离线缓存独立保存且不影响首页今日课程和课堂考勤。
- 课表界面全面优化：合并为极简单行顶栏（周次 + 学期胶囊），升级为 10 色不撞色圆角卡片与沉底教师/教室排版，弱化网格线并强化「今天」主色胶囊与整列淡底纹；列表视图同步统一配色。
- 修复考试页与首页待办未按考试时间排序导致「最近考试」显示错误的问题，已结束考试自动沉底并标注「已结束」。
- 修复公寓打卡统一身份登录改为 OAuth2 授权流程。
- 安全与工程加固：外网更新与外网图片请求隔离为严格系统 TLS 校验并限制可信下载地址、加固应用内更新安装路径校验、本地会话凭证（Cookie、蓝图会话与子系统 Token）升级为 AndroidKeyStore AES-GCM 加密存储、修复自定义 User-Agent 被拦截器覆盖、定位权限改为按需申请并拆分 Session 独立模块。

### What's New

- Added historical semester switching and a quick week picker to the timetable, with independent per-semester offline caches that keep Home's Today's Classes and classroom attendance unaffected.
- Redesigned the timetable UI with a compact single-row header (week controls + semester pill), a 10-color non-colliding rounded card palette with bottom-aligned teacher/room metadata, softer grid lines, and a solid primary pill + tinted column highlight for today; aligned the list view with the same palette.
- Fixed exam ordering on both the Exams screen and Home reminders so upcoming exams sort chronologically and highlight the true nearest exam, while finished exams move to the bottom with an ended label.
- Switched apartment check-in CAS login to the OAuth2 authorization flow.
- Security and architecture improvements: enforced standard system TLS and trusted GitHub URLs for updates/external images, validated APK install paths strictly inside the app update directory, encrypted persisted session cookies/tokens via AndroidKeyStore AES-GCM, preserved custom User-Agent headers, switched location permissions to on-demand prompts, and extracted dedicated helper modules from Session.

## 1.2.0

### 更新内容

- 首页和常用页面更新布局。底栏可切换首页、课表、成绩和我的。首页移除右上角的个人资料按钮和「下一节课」卡片。
- 课表支持用图标切换网格和列表。点击课表或首页「今日课程」中的课程，即可在下半屏查看日期、时间、教室和老师。签到入口在「课堂考勤」。
- 新增校历、校车时刻和请假销假。请假页面可查看记录和审批进度，并提交请假或销假申请。
- 新增一卡通充值、宿舍电费和热水充值。热水充值支持刷新一卡通余额。
- 课表支持缓存。修正校历周次、销假时长和课堂签到的坐标转换。

### What's New

- Updated the home screen and frequently used pages. The bottom bar switches between Home, Timetable, Grades, and Profile. The home page has a simpler header and no separate next-class card.
- Switch between timetable grid and list views with an icon. Tap a course in the timetable or Today's Classes to see its date, time, room, and teacher in a half-screen sheet. Sign in through Classroom Attendance.
- Added the academic calendar, campus shuttle schedules, and leave requests with approval tracking and cancellation.
- Added campus card top-ups, dorm electricity payments, and hot water top-ups. The hot water page can refresh your campus card balance.
- Added timetable caching and corrected academic week numbering, leave cancellation duration, and classroom check-in coordinate conversion.

## 1.1.0

### 更新内容

- 重发修复版（versionCode 12）：修复课堂考勤冷启动恢复时登录会话未同步、重载后请求凭证未更新导致的持续网关拦截；公共修复覆盖公寓和一卡通，校验日志不再记录完整凭证。
- 公共瑞数网关复用页面校验环境，减少课堂考勤、公寓和一卡通请求的重复校验；首次加载或校验失效时自动回退。
- 课堂签到优先显示签到状态，再加载教师和历史记录，减少重复课表请求。
- 统一操作提示：简短结果使用 Toast，错误和详细结果使用弹窗；使用说明和空状态保留在页面上。
- 提示按页面和账号隔离，离开页面时清理积压提示，避免重复弹出或跨页面残留。
- 改进夜间关闭、登录失效和网关错误的识别与展示，公寓、考勤和选课错误分别处理。
- 公寓两种打卡方式统一先获取围栏，再查询任务并提交。
- 修复选课页重复加载课程，以及相同关键词无法重新搜索的问题。
- 改进账号切换时的请求取消与会话清理、课表和教师信息加载，并补充回归测试。

### What's New

- Reissued as versionCode 12: restore login cookies before cold-start gateway recovery and sign the actual API request after reloading. The shared fix also covers apartment and campus-card requests, and verification logs no longer include full credentials.
- Reuse the Ruishu verification runtime across attendance, apartment, and campus-card requests, with fallback when initialization or verification is needed.
- Show classroom sign-in status before loading teachers and history, and avoid redundant timetable requests.
- Use Toasts for short results and dialogs for errors or detailed results; keep usage guidance and empty states on the page.
- Scope notices to each screen and account, and discard queued notices when leaving a screen.
- Improve service-closure, expired-login, and gateway error handling, with separate errors for apartment, attendance, and course selection.
- Fetch apartment fences before looking up the task and submitting through either punch mode.
- Fix duplicate course-selection loading and allow retrying the same search keyword.
- Improve request cancellation and session cleanup during account switching, timetable and teacher loading, and regression coverage.

## 1.0.9

### 更新内容

- 课表改用教务手机接口，按返回的周次和日期显示。10 月 7 日是第 6 周周三。
- 蓝途课表接口已停用。
- 课堂考勤登录失效后会重新登录，不再使用过期的 token。
- 瑞数站点由页面计算 cookie 后再请求；同一站点短时间内沿用刚通过的 cookie，打开页面更快。

### What's New

- The timetable uses the academic mobile API and follows the returned week and dates. October 7 is Wednesday of week 6.
- The Lantu timetable API is no longer used.
- Classroom attendance signs in again when the token is rejected, instead of retrying the expired token.
- Ruishu sites take a cookie from the page and then call the API. A cookie that just passed is reused briefly on that site, so screens open faster.

## 1.0.8

### 更新内容

- 仓库只保留 Android 客户端，已移除 Flutter 工程。
- 开屏图标保留「西南民族大学」，去掉下面的「民大助手」。

### What's New

- The repository now contains only the Android client. The Flutter project is removed.
- The splash icon keeps 「西南民族大学」 and no longer shows 「民大助手」 underneath.

## 1.0.7

### 更新内容

- 公寓打卡：卡片下方显示地图，标出打卡范围和当前位置。
- 课堂签到：按教室标出签到范围和中心点，地图对准中心。
- 课表：课程名尽量完整显示，颜色更亮，老师和教室紧挨课程名。
- 加载：功能页加载时只显示转圈；一卡通付款码出来就显示整页。
- 更新：发现新版本时弹窗显示更新说明，并可下载安装。
- 开屏：只显示图标，下面不再写「民大助手」。
- 深色模式底栏颜色更贴近页面。

### What's New

- Apartment punch shows a map with the punch area and your location.
- Classroom sign-in shows the room's sign area and its center, with the map zoomed on that point.
- Timetable course names wrap to fit, in brighter colors, with teacher and room under the name.
- Feature pages show only a spinner while loading; the campus card appears as soon as the payment QR is ready.
- A new release opens a dialog with the notes and a download.
- Splash shows only the icon, without the words 民大助手 underneath.
- The dark-mode bottom bar sits closer to the page color.

## 1.0.6

### 更新内容

- 课表：同一时间多门课选定后所有周都用这门；老师按上课周分开；教室名称尽量完整显示。
- 首页：已经下课的今日课程不再列出。
- 课堂考勤：按课程分组，点进签到再查活动；登录被踢回统一身份时改走页面登录。
- 我的：自动显示办事大厅头像，点头像可自定义或取消自定义。
- 更新：只查最新发行版，下载在通知栏进行，完成后可安装。
- 预测性返回跟手放慢，后面不再露出开屏图标。

### What's New

- Timetable: a chosen overlapping course applies to every week; teachers follow the week range; room names stay visible.
- Home: finished classes drop off today's list.
- Classroom attendance: group by course and probe the sign activity after opening it; if CAS bounces the ticket, fall back to the page login.
- Mine: show the campus-hall avatar, and tap it to set or clear a custom photo.
- Updates: check only the latest release and download in a notification, then install.
- Slow the predictive-back gesture so the splash icon no longer shows behind it.

## 1.0.5

### 更新内容

- 更新：关于页检查到新版本后应用内下载 APK 并安装，不再跳转浏览器。
- 课堂签到：连续采集高德定位、丢掉缓存点；活动时间按东八区显示。
- 一卡通：余额不再等明细；明细标题改为「今日余额使用明细」。
- 我的：头像可从相册选择并裁剪；不再使用蓝图 headImage。
- 崩溃 / ANR 上报到 Bugly，便于定位无响应问题。

### What's New

- In-app APK download and install from About when a new release is found.
- Classroom check-in: sample Amap continuously instead of the first cached fix; show activity times in UTC+8.
- Campus card: show balance without waiting for the ledger; title is “today’s transactions”.
- Mine: pick and crop a custom avatar; stop using Lantu headImage.
- Report crashes and ANRs to Bugly.

## 1.0.4

### 更新内容

- 课堂签到：GPS 转成校方围栏用的 GCJ-02，优先高德并在提交前刷新定位，减少人在教室却提示位置不对。
- 提示：签到、选课、复制等改为短 toast，不再挡住页面。
- 关于：启动时检查更新开关收到关于页。

### What's New

- Classroom check-in: convert GPS to GCJ-02, prefer Amap, and refresh the fix before punch so in-room signs fail less often.
- Prompts use short toasts instead of blocking the page.
- Move the launch update-check toggle into About.

## 1.0.3

### 更新内容

- 课堂签到：CAS 换票后同步课堂考勤会话，避免「认证失败」。
- 选课：已满按官网容量判断；已选课与官网已选列表对齐。
- 登录：已有账号只填充学号密码；蓝图已登录时自动补统一身份。
- 我的 / 首页：去掉重复功能入口和预约场馆。
- 教室位置：签到成功后本机保存。
- 开发者模式：关于页连点图标开启。

### What's New

- Classroom attendance: sync the ktkq session after a CAS ticket so sign-in no longer fails with auth errors.
- Course selection: treat full classes by official capacity; align selected courses with the registrar list.
- Login: saved accounts only fill student id and password; finish CAS when Lantu is already signed in.
- Mine / Home: drop duplicate entries and venue booking.
- Remember classroom coordinates after a successful sign-in.
- Developer mode: tap the About icon repeatedly to enable.

## 1.0.2

### 更新内容

- 自主选课：按官网分页拉课、选上课班级后提交；满员显示「已无余量」，不再弹出一串数字。
- 一卡通：付款码好了就显示；卡片下方单独加载余额使用明细；消费为支出、充值/圈存为收入。
- 课堂考勤：学期接口空返回时按日期落到当前学年学期，避免「未能确定当前学期」。
- 公寓打卡：识别 token 失效并自动重新登录后再请求。

### What's New

- Self-service selection: paginate like the official site, pick a teaching class, then submit; full classes show “no seats left”.
- Campus card: show the payment QR as soon as it is ready; load the ledger under the card; spend vs top-up signs.
- Attendance: if the term API is empty, fall back to the current school year/term.
- Dorm check-in: detect an expired token and log in again before retrying.

## 1.0.1

### 更新内容

- 修复登录 HTTPS 400。
- 个人信息班级显示教务班级名。
- 启动检查更新，关于页可手动检查。
- 登录已存账号改为学号后缀下拉。

### What's New

- Fix HTTPS 400 on login.
- Show the registrar class name on the profile.
- Check for updates on launch; About can check manually.
- Saved accounts use a student-id suffix dropdown.

## 1.0.0

### 更新内容

- 首个公开发布：课表、成绩、学分、考试、课堂考勤、一卡通、场馆预约、公寓打卡。

### What's New

- First public release: schedule, grades, credits, exams, classroom attendance, campus card, venues, and dorm check-in.
