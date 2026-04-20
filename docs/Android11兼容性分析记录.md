# IStationDevice Android 11 兼容性分析记录

## 1. 背景

- 当前项目是一个较早期的 Android 4.4 风格车载终端项目，现阶段目标是适配 Android 11 终端。
- `docs` 目录中已提供终端开发指南、外围设备协议、808 类平台协议、DVR 触摸协议和业务脑图。
- 当前结论先做项目分析沉淀，后续继续补充 PDF 协议细节和逐模块改造结果。

## 2. 当前总体判断

- 该项目可以迁移到 Android 11，但难度为`中高`。
- 难点不在页面，而在`旧硬件平台强绑定`、`JNI/串口/摄像头/GPIO 适配`、`系统级权限`、`老构建链`。
- 如果新终端厂商能提供：
  - 串口/GPIO/摄像头的最新映射
  - Android 11 对应 JNI 或 SDK
  - 系统签名或 priv-app 预装权限
  - 32 位兼容能力或 64 位替代 so
  那么项目具备继续迁移的基础。

## 3. 项目结构

### 3.1 根模块

- `app`
  - 主业务模块，包含 UI、调度协议、串口协议、GPS、摄像头、升级、文件导入导出、RFID 等。
- `WheelPicker`
  - 自定义滚轮选择器组件库。
- `CrashLibrary`
  - 崩溃采集库。

### 3.2 app 模块技术栈

- 构建链较老：
  - Android Gradle Plugin `3.3.2`
  - Gradle Wrapper 指向 `4.10.1`
  - `compileSdkVersion 27`
  - `targetSdkVersion 27`
- 依赖主要包括：
  - Support Library
  - ButterKnife
  - RxJava2 / Retrofit2 / OkHttp3
  - GreenDAO
  - SQLCipher
  - Bugly

### 3.3 代码分层

- `com.lhxy.istationdevice.ui`
  - 12 个 Activity，13 个 Fragment。
  - 核心入口是 `MainActivity`，文件约 6300 行，逻辑高度集中。
- `com.lhxy.istationdevice.serialport`
  - 外围屏、路牌、DVR 等串口协议封装。
- `com.lhxy.istationdevice.socket`
  - 平台长连接、心跳、注册、808/AL808/ALINK 收发处理。
- `com.lhxy.istationdevice.gps`
  - GPS 串口数据解析。
- `com.lhxy.istationdevice.common.service`
  - 广告平台、资源下载、FTP 下载、App 升级等后台服务。
- `com.lhxy.istationdevice.common.utils`
  - 文件、存储、网络、系统、安装、压缩等工具类。
- `com.lhxy.istationdevice.greendao.gen`
  - 数据库模型和 DAO 生成代码。

### 3.4 当前架构特点

- 项目不是典型分层清晰的新架构项目，而是`大 Activity 驱动 + 大量工具类 + 硬件接口直连`。
- `MainActivity` 同时承担：
  - 主界面展示
  - GPS 处理
  - 485 报站与外设通信
  - 808/AL808/ALINK 平台交互
  - 摄像头显示和切换
  - RFID 读卡
  - TTS 与音频控制
  - 服务启动、升级、文件下载等
- 这意味着 Android 11 适配时，改动会集中且耦合度高。

## 4. docs 文档与源码对应关系

### 4.1 `公交调度.png`

- 这张图更像`平台侧公交调度系统功能脑图`，不是终端 App 的页面结构图。
- 图中包含：
  - 系统管理
  - 资料管理
  - 运营监控
  - 调度设置
  - 固件管理
  - 统计报表
  - 运营图表
  - 运营排班
- 终端 App 只是该整体调度体系中的一个终端节点。

### 4.2 `AL-M90_RK3568_android11_开发指南-20240624.doc`

- 这是新 Android 11 终端的硬件能力说明，属于迁移工作的关键文档。
- 关键点包括：
  - Android 11
  - RK3568 平台
  - 分辨率 `1280x800`
  - 串口映射
  - GPS/北斗支持
  - IO/GPIO
  - RFID
  - 摄像头
  - CAN
  - 系统签名
- 文档里已经写明新板卡串口分配，这与当前代码中的硬编码口位有明显差异。

### 4.3 `LHXY-TD-LED2协议-20230613.doc`

- 与源码中的 `TongDaProtocol` 是明显对应的。
- 注释中的协议格式与文档一致：
  - `0xBB + ADDR + LEN + CMD + DATA + SUML + SUMH + 0x55`
- 当前代码已实现：
  - 报站
  - 线路名
  - 线路状态
  - 侧牌站点
  - 车内屏等协议生成

### 4.4 `JTT 808-2019.PDF.pdf` / `北斗通讯协议技术规范(书签版).PDF`

- 对应代码中的：
  - `Generate808ReqPackage`
  - `GenerateAL808ReqPackage`
  - `SocketManage`
- 当前项目已经支持：
  - `808`
  - `AL808`
  - `ALINK`
- 说明该终端不是只做本地报站，还承担平台接入、心跳、位置汇报、报站、升级、司机签到、线路切换等功能。

### 4.5 `调度主机对接DVR触摸协议-20250321.docx`

- 文档描述的是 DVR 触摸坐标协议：
  - 帧头 `55 AA`
  - 长度 `05`
  - X/Y 坐标
  - 按下/松开状态
  - 校验
- 文档还明确区分了：
  - `M90` 坐标系：`1280x800`
  - `K80` 坐标系：`1024x600`
- 当前源码里未看到对应的触摸坐标发包实现。
- 现有代码只有：
  - DVR 按键协议
  - DVR 视频预览
- 说明`DVR 触摸适配目前是缺口项`，迁移时需要补。

### 4.6 `公交平台-第三方平台对接协议文档.doc`

- 该文档描述的是 WebService + JSON/Base64/GZip 的平台接口定义。
- 当前源码中未发现 SOAP/WSDL 相关调用链。
- 初步判断：
  - 这份文档更偏平台侧接口说明
  - 不是当前终端运行主链路
  - 可作为后续平台联调备用参考

## 5. 目前已识别出的关键协议和设备能力

### 5.1 调度平台协议

- `ALINK`
- `808`
- `AL808`

### 5.2 RS485 外围屏/路牌协议

- `通达`
- `恒舞`
- `武汉乐的`
- `LED导程牌`
- `LHXY`
- `HW3`
- 代码中还存在 `NiKeProtocol` 等扩展实现

### 5.3 本地硬件能力

- GPS/北斗串口读取
- DVR 232 协议控制
- 多路模拟摄像头预览
- GPIO 控制摄像头、电喇叭、TTS 喇叭等
- RFID 刷卡
- 语音播报与对讲
- FTP/平台下载资源与升级
- U 盘/TF 卡导入导出

## 6. Android 11 迁移的主要难点

### 6.1 旧硬件平台强绑定

- 当前项目明显是旧 `K80` 平台项目。
- 代码和资源中大量写死：
  - `K80`
  - `K80.apk`
  - `com.lhxy.rebootk80`
- 同时代码中大量出现：
  - `softwinner`
  - `sunxi`
  - `/sys/class/gpio_sw`
  - `/sys/class/sunxi_info/sys_info`
- 这说明项目原始目标板卡大概率是 Allwinner/sunxi 系平台，而不是 RK3568。

### 6.2 串口口位与新终端不一致

- 代码中硬编码的串口包括：
  - `/dev/ttyS2`
  - `/dev/ttyS3`
  - `/dev/ttyS5`
- 用途大致为：
  - GPS 数据读取
  - DVR 232
  - RS485 外设
- M90 开发指南中的口位分配是另一套映射：
  - `ttyS3` RS232-1
  - `ttyS4` RS232-2
  - `ttyS5` GPS
  - `ttyS7` RS485-1
  - `ttyS9` RS485-2
- 更关键的是，当前串口库在打开设备节点前会先尝试：
  - 调 `/system/bin/su`
  - 执行 `chmod 666 /dev/ttySx`
- 这意味着即使口位映射对上了，也还要确认新终端是否允许旧串口打开方式继续工作。
- 结论：
  - 当前串口实现不能直接照搬到新终端
  - 必须重新核对口位并抽象化配置
  - 还必须确认串口节点权限模型

### 6.3 GPIO 与 sysfs 节点大概率全部要重适配

- 当前 `Gpio` 类直接操作：
  - `/sys/class/gpio_sw/P...`
  - `/sys/class/gpio_sw/gpio_pin_12`
  - `/sys/class/gpio_sw/gpio_pin_13`
- 还依赖 `libgpio_jni.so`
- 这类路径明显是旧平台节点命名，不应假设在 RK3568 上仍然存在。
- 新终端如采用新的内核节点、HAL 或 JNI SDK，则这一块需要整体替换。

### 6.4 摄像头访问方式很脆弱

- 当前使用的是旧版 `android.hardware.Camera`。
- 并且直接按编号打开：
  - `Camera.open(4)`
  - `Camera.open(5)`
  - `Camera.open(6)`
  - `Camera.open(7)`
- 这依赖旧终端把模拟通道映射成固定 Camera ID。
- M90 文档里描述的是 `CAMERA0~CAMERA3`。
- 迁移风险包括：
  - Camera ID 不一致
  - Android 11/新 BSP 的兼容层不同
  - 模拟摄像头的 preview 参数需重新验证

### 6.5 JNI so 风险很高

- 当前 jniLibs 中只有：
  - `armeabi/libgpio_jni.so`
  - `armeabi/libscan.so`
  - `armeabi/libserial_port.so`
  - `armeabi-v7a/librfid-lib.so`
- 这些 so 基本都是 32 位 ARM so。
- 未提供 `arm64-v8a` 版本。
- Android 11 新终端如果是：
  - 仅 64 位用户空间
  - 或厂商更换底层接口
  则这些 so 会成为直接阻塞项。

### 6.6 系统级权限依赖重

- 项目内存在以下高权限操作：
  - `pm install -r` 静默安装
  - `PowerManager.reboot()`
  - `AlarmManager.setTime()`
  - `Settings.System.putInt()`
- Manifest 里声明了很多普通三方 App 不可靠或不能直接使用的权限：
  - `INSTALL_PACKAGES`
  - `REQUEST_INSTALL_PACKAGES`
  - `REBOOT`
  - `WRITE_MEDIA_STORAGE`
  - `WRITE_SETTINGS`
  - `READ_LOGS`
- 结论：
  - 该项目在 Android 11 上若想完整保留能力，基本要求系统签名或厂商预装授权。

### 6.7 存储模型老

- 项目大量使用：
  - `Environment.getExternalStorageDirectory()`
  - 固定根目录写法
  - 手扫 `/storage/sdcard1`、`/mnt/usb_storage`、`/mnt/extsd`、`/storage/udisk`
- 当前 `targetSdkVersion` 还是 27，所以短期内若只追求“跑在 Android 11 上”，可以暂时沿旧模式验证。
- 但如果后续要把 targetSdk 升到 30 以上，存储访问将成为重点重构项。

### 6.8 构建环境老旧

- `gradle-wrapper.properties` 仍在，但仓库缺少 `gradlew` / `gradlew.bat` 脚本。
- `local.properties` 仍然是旧开发机绝对路径。
- 构建依赖较老，并依赖 `jcenter`。
- 当前环境是 JDK 17，直接编这类旧工程通常还需要补齐：
  - 旧版 Gradle wrapper
  - 兼容 JDK
  - SDK/NDK 路径
  - 旧依赖镜像

## 7. 目前最需要优先核实的阻塞项

### 7.1 新终端硬件/BSP 信息

- 新板卡是否支持 32 位应用
- 是否提供对应 JNI/SDK
- GPIO 控制接口是什么
- 串口最终口位是什么
- 摄像头实际 Camera ID 映射是什么
- 串口节点默认权限是否允许应用直接打开，若否则是否保留 `su` / 系统授权
- RFID/扫码接口是否兼容旧 so
- 是否支持系统签名或 priv-app 预装

### 7.2 业务功能是否必须全保留

- 是否必须保留静默升级
- 是否必须保留系统时间校时
- 是否必须保留自动重启
- 是否必须保留多路 DVR 预览
- 是否必须补齐 DVR 触摸控制

如果这些需求可以裁剪，迁移难度会明显下降。

## 8. 建议实施路径

### 阶段 1：做“跑起来”的最小适配

- 先不要急着升 `targetSdk 30+`
- 以 Android 11 设备上可运行、可启动、主流程不崩为第一目标
- 优先解决：
  - 构建环境恢复
  - JNI/ABI 可用性
  - 串口库是否能成功打开设备节点
  - 串口/GPIO/摄像头可访问
  - 关键主流程验证
- 这一阶段建议把硬件初始化改成`失败可降级`：
  - 单项硬件不可用时不阻塞 App 启动
  - 先把“能进主界面、能保存配置、能跑纯软件流程”跑通

### 阶段 2：抽硬件适配层

- 把这些从业务代码里抽出来：
  - 串口号
  - GPIO 节点
  - Camera ID
  - 设备 ID 获取
  - RFID 接口
- 至少支持两套配置：
  - `K80`
  - `M90`
- 避免继续在 `MainActivity` 里硬编码。

### 阶段 3：补缺失协议

- 按 `调度主机对接DVR触摸协议-20250321.docx`
- 新增 DVR 触摸坐标上报能力：
  - 触摸事件采集
  - 坐标换算
  - 按下/松开状态
  - 协议打包与校验

### 阶段 4：做关键链路联调

- GPS
- RS485 报站屏/路牌
- DVR 232 与视频预览
- RFID
- 808/AL808/ALINK 平台接入
- FTP 下载和升级
- U 盘/TF 卡导入导出

### 阶段 5：长期整理

- AndroidX 迁移
- 构建链升级
- 存储访问整改
- targetSdk 提升
- 大类职责拆分，降低 `MainActivity` 耦合

## 9. 当前阶段的结论

- 本项目不是单纯 Android API 兼容问题，而是`平台适配型改造项目`。
- 真正的难点有四类：
  - 旧硬件平台写死
  - 32 位 JNI so
  - 系统级权限依赖
  - DVR 触摸协议尚未落地
- 如果厂商支持到位，项目具备迁移可能。
- 如果厂商不提供系统权限/JNI 替代，很多能力会被卡死。

## 10. 补充说明

- 当前环境已经确认可用：
  - `pdftotext`
  - `pdftoipe`
- 后续可继续把下面几份 PDF 转为文本后补充到本记录：
  - `JTT 808-2019.PDF.pdf`
  - `北斗通讯协议技术规范(书签版).PDF`
  - `城市公共交通调度车载信息终端与外围设备通信协议20180926.pdf`
