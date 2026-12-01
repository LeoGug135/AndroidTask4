# 实验4：Android Intent实验报告

## 一、实验目的

1. 理解 Android `Intent` 的基本作用，掌握显式 Intent 与隐式 Intent 的区别及应用场景。
2. 掌握通过 `Activity Result API` 启动系统 Photo Picker，并获取、预览用户选择的图片。
3. 理解 `Uri` 与媒体资源访问的关系，了解系统照片选择器提供的按需授权机制。
4. 掌握使用 Action、Data、Category 和 MIME Type 描述操作请求，实现浏览器、拨号、短信、地图、邮件、分享及系统设置的调用。
5. 掌握目标应用缺失时的异常处理，并解决高版本 Android 边到边显示导致的界面遮挡问题。

## 二、实验环境

* **操作系统：** Windows 11
* **开发工具：** Android Studio
* **开发语言：** Java，项目源码兼容级别为 Java 11
* **构建环境：** Android Studio JBR 25.0.2、Gradle 9.5.0、Android Gradle Plugin 9.3.0
* **SDK 配置：** `compileSdk = 37`、`targetSdk = 37`、`minSdk = 24`
* **运行环境：** Pixel 6 模拟器，Android API 37
* **主要依赖：** AndroidX Activity 1.8.0、AppCompat 1.6.1、Material Components 1.10.0
* **项目名称与包名：** `AndroidTask4`，`com.example.androidtask4`

## 三、实验项目结构

本项目采用单项目多 Activity 结构。主页面使用 `ListView` 展示两个实验入口，通过显式 Intent 跳转到对应页面；实验内部再通过系统照片选择器和隐式 Intent 完成跨应用交互。

* `MainActivity.java`：应用入口，展示“Photo Picker 图片选择与预览”和“隐式 Intent 工具箱”两个列表项。
* `PhotoPickerActivity.java`：注册图片选择结果回调，启动系统照片选择器，并使用返回的图片 URI 更新预览。
* `IntentToolboxActivity.java`：处理七个工具按钮的点击事件，构造隐式 Intent，并统一处理目标应用缺失的异常。
* `SystemBarInsets.java`：封装系统栏与刘海区域的安全边距处理，供两个实验页面使用。
* `res/layout/activity_main.xml`：首页实验入口列表。
* `res/layout/activity_photo_picker.xml`：图片预览区、无图片占位文字及选择按钮。
* `res/layout/activity_intent_toolbox.xml`：使用 `ScrollView` 和纵向 `LinearLayout` 排列七个功能按钮。
* `AndroidManifest.xml`：注册三个 Activity。首页作为启动入口，两个实验页面设置为 `android:exported="false"`。

首页与工具箱页面如下：

| **实验入口列表** | **隐式 Intent 工具箱** |
|:---:|:---:|
| ![实验入口列表](./image/task4_home.png) | ![隐式 Intent 工具箱](./image/task4_toolbox.png) |
| 首页提供两个实验入口，点击列表项进入相应 Activity。 | 七个按钮分别对应网页、拨号、短信、地图、邮件、分享和设置。 |

*分析：左图为实验入口列表，右图为工具箱。应用内部跳转明确指定目标 Activity；工具箱调用外部应用时只描述操作和数据，由系统匹配可处理请求的应用。*

---

## 四、实验内容与步骤

### 任务1：Photo Picker 图片选择与预览

**1. 实验要求**：开发一个图片选择应用。用户点击按钮后进入系统照片选择器，选择一张图片并返回原页面显示；再次选择时更新已有预览。

**2. 关键代码**：

在 `PhotoPickerActivity.java` 的 `onCreate()` 中，先绑定 `ImageView`、占位文字和按钮，再注册 `ActivityResultContracts.PickVisualMedia`。系统返回非空 URI 时更新图片、隐藏占位文字，并将按钮改为“重新选择”。

```java
imageView = findViewById(R.id.imageView);
placeholder = findViewById(R.id.placeholder);
btnPick = findViewById(R.id.btnPick);

pickMedia = registerForActivityResult(
        new ActivityResultContracts.PickVisualMedia(),
        uri -> {
            if (uri != null) {
                imageView.setImageURI(uri);
                placeholder.setVisibility(View.GONE);
                btnPick.setText("重新选择");
            } else {
                Toast.makeText(this, "未选择图片", Toast.LENGTH_SHORT).show();
            }
        }
);

btnPick.setOnClickListener(v -> {
    PickVisualMediaRequest request =
            new PickVisualMediaRequest.Builder()
                    .setMediaType(
                            ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE
                    )
                    .build();
    pickMedia.launch(request);
});
```

布局中使用 `FrameLayout` 叠放图片和“暂无图片”文字，预览区通过 `layout_weight="1"` 占据按钮之外的剩余空间。图片采用 `centerInside`，在保持宽高比的前提下显示。

```xml
<ImageView
    android:id="@+id/imageView"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:scaleType="centerInside"
    android:contentDescription="已选图片" />

<TextView
    android:id="@+id/placeholder"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:layout_gravity="center"
    android:text="暂无图片"
    android:textSize="20sp" />
```

具体操作步骤如下：

1. 从首页进入实验一，确认预览区域显示“暂无图片”。
2. 点击“选择图片”，进入系统 Photo Picker，选择第一张测试图片并点击系统“完成”。
3. 返回应用后，确认红色测试图片显示在预览区域，按钮文字更新为“重新选择”。
4. 再次进入照片选择器，选择第二张测试图片，确认预览替换为蓝色图片。

**3. 运行截图**：

| **图片选择初始页面** | **系统照片选择器** |
|:---:|:---:|
| ![图片选择初始页面](./image/task4_photo_initial.png) | ![系统照片选择器](./image/task4_photo_picker.png) |
| 预览区显示“暂无图片”，底部按钮用于打开系统照片选择器。 | 从设备照片中选择一张图片，再由系统返回所选图片的 URI。 |

| **首次选择后的图片预览** | **再次选择后的预览更新** |
|:---:|:---:|
| ![首次选择后的图片预览](./image/task4_photo_first.png) | ![再次选择后的预览更新](./image/task4_photo_updated.png) |
| 首次选择红色测试图片后，显示预览并将按钮更新为“重新选择”。 | 再次选择蓝色测试图片后，原预览被替换，说明结果回调能够更新内容。 |

两张纯色图片为本次功能验证使用的测试图片。

*分析：图片内容由系统通过 URI 返回，应用直接使用 `setImageURI()` 读取获准访问的资源，无需把 URI 当作本地文件路径处理。本项目没有声明读取整个媒体库的存储权限；使用系统选择器可以让用户只授权所选图片。再次选择仍进入同一个结果回调，因此能够替换当前预览。用户取消选择时 URI 为空，代码只提示“未选择图片”，不会主动清空已有图片。*

### 任务2：使用隐式 Intent 调用系统应用

**1. 实验要求**：开发“Intent 工具箱”，通过不同按钮调用浏览器、拨号、短信、地图、邮件、分享和系统设置。拨号、短信和邮件仅打开相应界面，不在应用中自动拨打或发送。

**2. 关键代码**：

在 `IntentToolboxActivity.java` 中分别设置按钮监听。不同功能使用不同 Action 和 URI scheme，文本分享另外指定 MIME Type。

| 按钮功能 | Action | Data 或 MIME Type | 传入的数据 |
|---|---|---|---|
| 打开网页 | `ACTION_VIEW` | `https:` | `https://www.fjnu.edu.cn` |
| 打开拨号界面 | `ACTION_DIAL` | `tel:` | 电话号码 `10086` |
| 编辑短信 | `ACTION_SENDTO` | `smsto:` | 收件人 `10086`，短信正文 |
| 打开地图 | `ACTION_VIEW` | `geo:` | 搜索“福建师范大学” |
| 编辑邮件 | `ACTION_SENDTO` | `mailto:` | 收件人、主题、正文 |
| 分享文本 | `ACTION_SEND` | `text/plain` | “分享自 Intent 工具箱” |
| 打开系统设置 | `Settings.ACTION_SETTINGS` | 不需要 Data | 系统设置首页 |

网页、拨号、短信与地图的实现如下：

```java
// 打开指定网页
findViewById(R.id.btnWeb).setOnClickListener(v ->
        safeStart(new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://www.fjnu.edu.cn")))
);

// 进入拨号界面，不直接拨打
findViewById(R.id.btnDial).setOnClickListener(v ->
        safeStart(new Intent(Intent.ACTION_DIAL,
                Uri.parse("tel:10086")))
);

// 预填短信收件人与内容
findViewById(R.id.btnSms).setOnClickListener(v -> {
    Intent intent = new Intent(Intent.ACTION_SENDTO,
            Uri.parse("smsto:10086"));
    intent.putExtra("sms_body", "你好，这是一条预填短信");
    safeStart(intent);
});

// 使用经过编码的中文地址进行地图搜索
findViewById(R.id.btnMap).setOnClickListener(v -> {
    Uri uri = Uri.parse("geo:0,0?q=" + Uri.encode("福建师范大学"));
    safeStart(new Intent(Intent.ACTION_VIEW, uri));
});
```

邮件、文本分享和设置页面的实现如下。邮件字段同时写入 `mailto` 参数与 Intent extras，以兼容不同邮件应用的读取方式。

```java
findViewById(R.id.btnMail).setOnClickListener(v -> {
    Uri mailUri = Uri.parse("mailto:test@example.com"
            + "?subject=" + Uri.encode("实验4 Intent")
            + "&body=" + Uri.encode("这是邮件正文"));
    Intent intent = new Intent(Intent.ACTION_SENDTO, mailUri);
    intent.putExtra(Intent.EXTRA_EMAIL, new String[]{"test@example.com"});
    intent.putExtra(Intent.EXTRA_SUBJECT, "实验4 Intent");
    intent.putExtra(Intent.EXTRA_TEXT, "这是邮件正文");
    safeStart(intent);
});

findViewById(R.id.btnShare).setOnClickListener(v -> {
    Intent intent = new Intent(Intent.ACTION_SEND);
    intent.setType("text/plain");
    intent.putExtra(Intent.EXTRA_TEXT, "分享自 Intent 工具箱");
    safeStart(Intent.createChooser(intent, "分享文本"));
});

findViewById(R.id.btnSettings).setOnClickListener(v ->
        safeStart(new Intent(Settings.ACTION_SETTINGS))
);
```

工具箱的七个按钮均通过 `safeStart()` 启动目标页面，避免没有合适应用时直接抛出异常：

```java
private void safeStart(Intent intent) {
    try {
        startActivity(intent);
    } catch (ActivityNotFoundException e) {
        Toast.makeText(this,
                "未找到可处理该操作的应用",
                Toast.LENGTH_SHORT).show();
    }
}
```

具体操作步骤如下：

1. 从首页进入“隐式 Intent 工具箱”，依次点击七个按钮。
2. 在拨号界面检查号码是否为 `10086`，保持待拨号状态。
3. 在短信界面检查收件人与正文，在分享面板检查分享文本，不执行发送或选择分享目标。
4. 检查浏览器收到的网址及网站正文，确认地图底图与“福建师范大学”搜索结果正常显示，并确认系统设置能够打开。
5. 点击“编辑邮件”，确认能够启动 Gmail；由于模拟器未配置邮箱账号，邮件编辑页的最终字段显示留待具备账号的设备补验。

**3. 运行截图**：

| **拨号界面与预填号码** | **短信编辑与预填内容** |
|:---:|:---:|
| ![拨号界面与预填号码](./image/task4_dial.png) | ![短信编辑与预填内容](./image/task4_sms.png) |
| 拨号页面预填10086，仍需用户点击拨号按钮，不会自动拨打。 | 收件人为10086，输入框显示预填短信正文，本次未执行发送。 |

| **系统文本分享面板** | **设备系统设置页面** |
|:---:|:---:|
| ![系统文本分享面板](./image/task4_share.png) | ![设备系统设置页面](./image/task4_settings.png) |
| 系统分享面板显示“分享自 Intent 工具箱”，并列出可接收文本的应用。 | 通过设置 Action 进入设备设置首页，显示网络、应用和通知等设置项。 |

| **浏览器打开指定网页** | **地图按地址搜索位置** |
|:---:|:---:|
| ![浏览器打开指定网页](./image/task4_web.png) | ![地图按地址搜索位置](./image/task4_map.png) |
| 浏览器收到福建师范大学网址，并成功显示学校网站正文，验证网页调用及联网效果。 | 地图搜索“福建师范大学”，显示地图底图、地点结果及路线入口，验证中文地址传递。 |

| **邮件应用启动成功** | **邮件编辑的账号前置条件** |
|:---:|:---:|
| ![邮件应用启动成功](./image/task4_mail.png) | ![邮件编辑的账号前置条件](./image/task4_mail_setup.png) |
| 点击“编辑邮件”后进入 Gmail。该界面证明调用成功，不代表已进入邮件编辑页。 | 跳过引导后提示添加邮箱账号；本次未登录账号，邮件编辑页的预填显示仍需补验。 |

*分析：隐式 Intent 的核心是描述“希望执行什么操作”和“操作什么数据”。`ACTION_VIEW` 配合不同 URI scheme 可以交给浏览器或地图处理；`ACTION_DIAL` 只进入拨号界面；`ACTION_SENDTO` 配合 `smsto:`、`mailto:` 限定短信或邮件场景；`ACTION_SEND` 配合 `text/plain` 描述文本分享。Category 参与 Intent Filter 匹配，本实验没有额外添加业务 Category；系统会按普通 Activity 启动的默认匹配规则查找处理应用。*

### 构建与运行检查

完成代码后，在原项目目录执行以下 Gradle 任务，并在模拟器中安装生成的调试 APK：

```text
:app:assembleDebug
:app:testDebugUnitTest
:app:lintDebug
```

| 检查项目 | 实际结果 |
|---|---|
| 调试 APK 构建 | 成功，生成并安装修复版 APK |
| 现有单元测试 | 1项通过，0失败、0错误；该项为模板算术测试，不代替功能交互验证 |
| Android Lint | 0错误、12警告；警告为布局文字硬编码和未使用颜色资源 |
| 图片选择与更新 | 初次选择、返回预览和再次替换均通过 |
| 工具箱交互 | 七个按钮均能调起对应界面；拨号号码、短信正文、分享文本和地图搜索词正确 |
| 外部服务验证范围 | 网页正文和地图在线搜索结果已通过；邮件编辑页最终字段显示仍需已配置邮箱的设备补验 |

---

## 五、实验中遇到的问题与解决

### 问题1：边到边显示导致顶部按钮被状态栏遮挡

**【问题现象】**

在 API 37 模拟器中，工具箱的“打开网页”按钮与系统状态栏重叠，点击按钮中心没有反应，点击下半部才会启动浏览器。图片预览区域的顶部也伸入状态栏。

**【原本的代码与问题】**

```java
setContentView(R.layout.activity_intent_toolbox);
setTitle("实验二：Intent 工具箱");
// 页面没有应用系统栏 Insets
```

**导致问题**：页面内容采用边到边显示，但根布局未处理系统栏的安全边距。在本次1080×2400的模拟器中，状态栏约占顶部128像素，网页按钮原范围为 `[63,63][1017,189]`，中心纵坐标126落在状态栏区域，因此点击被系统栏拦截。

**【修改与解决】**

为两个实验布局的根节点添加 ID，并在 Activity 中统一启用边到边显示、应用安全边距：

```java
// IntentToolboxActivity.java
EdgeToEdge.enable(this);
setContentView(R.layout.activity_intent_toolbox);
SystemBarInsets.apply(findViewById(R.id.toolboxRoot));

// PhotoPickerActivity.java 中采用相同处理
EdgeToEdge.enable(this);
setContentView(R.layout.activity_photo_picker);
SystemBarInsets.apply(findViewById(R.id.photoPickerRoot));
```

`SystemBarInsets.apply()` 的关键逻辑如下：

```java
static void apply(View root) {
    final int left = root.getPaddingLeft();
    final int top = root.getPaddingTop();
    final int right = root.getPaddingRight();
    final int bottom = root.getPaddingBottom();

    ViewCompat.setOnApplyWindowInsetsListener(root, (view, windowInsets) -> {
        Insets bars = windowInsets.getInsets(
                WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
        view.setPadding(left + bars.left, top + bars.top,
                right + bars.right, bottom + bars.bottom);
        return windowInsets;
    });
    ViewCompat.requestApplyInsets(root);
}
```

**原理剖析**：通过 `WindowInsetsCompat` 获取当前系统栏和屏幕刘海实际占据的空间，再加到布局原有内边距上，避免硬编码状态栏高度。原有内边距在监听器外保存，因此系统多次分发 Insets 时不会不断叠加。修复后，网页按钮范围变为 `[63,191][1017,317]`，中心纵坐标254位于状态栏下方，中心点击能够正常启动浏览器；图片选择按钮下沿为2274像素，也位于底部导航栏上方。

| **修复前：状态栏遮挡按钮** | **修复后：内容避让系统栏** |
|:---:|:---:|
| ![修复前：状态栏遮挡按钮](./image/task4_toolbox_before.png) | ![修复后：内容避让系统栏](./image/task4_toolbox.png) |
| 修复前记录：顶部按钮侵入状态栏区域，按钮中心点击不能正常触发。 | 修复后记录：保留原有布局内边距，再叠加系统 Insets，顶部按钮可以正常点击。 |

---

### 问题2：邮件预填需要兼顾 URI 参数与 Intent extras

**【问题现象与风险】**

最初邮件调用只在 `mailto:` 中填写收件人，主题和正文通过 extras 提供。不同邮件客户端对 extras 的处理方式可能不同，需要提高字段传递的兼容性。本次没有复现“主题或正文丢失”，因为 Gmail 尚未配置邮箱账号，无法直接进入编辑页验证。

**【原本的代码与问题】**

```java
Intent intent = new Intent(Intent.ACTION_SENDTO,
        Uri.parse("mailto:test@example.com"));
intent.putExtra(Intent.EXTRA_SUBJECT, "实验4 Intent");
intent.putExtra(Intent.EXTRA_TEXT, "这是邮件正文");
```

**【修改与解决】**

在保留 extras 的同时，把主题和正文加入经过编码的 `mailto` 查询参数，并补充收件人数组：

```java
Uri mailUri = Uri.parse("mailto:test@example.com"
        + "?subject=" + Uri.encode("实验4 Intent")
        + "&body=" + Uri.encode("这是邮件正文"));
Intent intent = new Intent(Intent.ACTION_SENDTO, mailUri);
intent.putExtra(Intent.EXTRA_EMAIL, new String[]{"test@example.com"});
intent.putExtra(Intent.EXTRA_SUBJECT, "实验4 Intent");
intent.putExtra(Intent.EXTRA_TEXT, "这是邮件正文");
safeStart(intent);
```

**原理剖析**：URI 查询参数和 Intent extras 为接收端提供两种读取方式，`Uri.encode()` 可以避免中文、空格及特殊字符破坏 URI 结构。该修改属于兼容性加固；实际已验证 Gmail 能被调起，编辑页的三个字段是否完整保留仍需在已配置邮箱的设备上确认。

---

### 问题3：跨应用调用需要处理目标应用缺失

**【问题场景】**

不同设备不一定安装地图或邮件应用。如果直接调用 `startActivity()`，且系统找不到匹配的 Activity，会抛出 `ActivityNotFoundException`。这属于需要在实现中处理的兼容场景，本次没有通过卸载系统应用制造缺失环境。

**【处理方式】**

将启动逻辑集中到任务二所示的 `safeStart()` 方法中，捕获异常后提示“未找到可处理该操作的应用”。七个按钮均使用这一入口。

**原理剖析**：隐式 Intent 的匹配结果由设备安装的应用及其 Intent Filter 决定，不应假设所有设备都存在同一个处理应用。捕获启动时的异常，可以在没有目标应用时保留当前页面并向用户说明原因。

---

### 问题4：模拟器无法联网导致网页和地图内容加载失败

**【问题现象】**

浏览器已收到正确网址，却显示未连接到互联网；地图搜索框显示了正确地址，但不能完成在线搜索。排查发现模拟器未连接 `AndroidWifi`，原生域名解析也失败；电脑能够解析域名，并启用了 `127.0.0.1:7897` 本地代理，但模拟器未配置相应代理。

**【修改与解决】**

重新连接模拟器的虚拟 Wi-Fi，并让 Android 使用电脑现有的 HTTP 代理：

```powershell
adb shell cmd wifi connect-network AndroidWifi open
adb shell settings put global http_proxy 10.0.2.2:7897
```

**原理剖析**：`10.0.2.2` 是 Android Emulator 访问电脑回环地址的特殊地址。模拟器中的 `127.0.0.1` 指向模拟器自身，不能直接当作电脑地址使用。配置 `10.0.2.2:7897` 后，浏览器和地图通过电脑的代理完成 HTTP/HTTPS 请求。该代理配置依赖电脑本地代理持续运行。随后在模拟器启动参数中加入 `-dns-server 192.168.0.1,223.5.5.5`，原生域名解析与 ping 也已验证恢复。

**【验证结果】**

Android 已将当前 Wi-Fi 标记为 `VALIDATED`；百度首页和福建师范大学网站正文正常加载，Google Maps 显示地图底图、大学地点及路线入口。由此确认本次实验的网页与地图联网效果已通过。Gmail 尚未配置邮箱账号，邮件编辑页的最终预填显示仍需补验。

---

## 六、实验总结

本次实验完成了图片选择与预览、隐式 Intent 工具箱两个任务的代码实现，并通过实际运行理解了应用内部跳转与跨应用交互的区别。首页使用显式 Intent 指定目标 Activity；工具箱根据操作类型构造 Action、URI 和 MIME Type，由系统选择处理应用。

在图片选择任务中，我掌握了 Activity Result API 的注册、启动和回调流程，理解了 URI 是访问媒体内容的标识，而不一定是可直接读取的文件路径。系统照片选择器可以把访问范围限定到用户选择的图片，减少应用对整个媒体库的访问需求。

在工具箱任务中，我理解了 `ACTION_DIAL` 与直接拨打电话的区别，以及 `ACTION_SENDTO`、`ACTION_SEND` 在定向编辑和内容分享中的用途。同时，通过修复系统栏遮挡问题，认识到高版本 Android 界面适配应依据实际 Insets 计算安全区域，并保留原有布局内边距。

本项目已完成 APK 构建、现有单元测试和 Lint 检查，图片交互及七个工具箱入口均完成运行验证。修复模拟器网络配置后，福建师范大学网页正文和地图在线搜索结果也已通过实测。邮件编辑页的预填显示仍需在已配置邮箱账号的设备上补验，不能将“成功调起外部应用”等同于所有外部服务结果均已验证。
