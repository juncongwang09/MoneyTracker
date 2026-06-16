我的第一个vibecoding项目这是一个简单的记账软件
MoneyTracker/
├── build.gradle.kts                    # 根构建脚本
├── settings.gradle.kts                 # 项目设置
├── gradle.properties                   # Gradle 属性
├── local.properties                    # 本地配置
├── .gitignore
├── gradle/
│   ├── libs.versions.toml              # 依赖版本管理
│   └── wrapper/
│       └── gradle-wrapper.properties
│
└── app/
    ├── build.gradle.kts                # 模块构建脚本
    ├── proguard-rules.pro              # 混淆规则
    └── src/main/
        ├── AndroidManifest.xml
        │
        ├── java/com/moneytracker/app/
        │   ├── MainActivity.kt         # 入口 Activity
        │   ├── MoneyApplication.kt     # Application 类
        │   │
        │   ├── data/                   # 数据层
        │   │   ├── dao/
        │   │   │   ├── BudgetDao.kt        # 预算 DAO
        │   │   │   ├── CategoryDao.kt      # 分类 DAO
        │   │   │   └── TransactionDao.kt   # 交易 DAO
        │   │   ├── db/
        │   │   │   └── AppDatabase.kt      # Room 数据库
        │   │   ├── entity/
        │   │   │   ├── Budget.kt           # 预算实体
        │   │   │   ├── Category.kt         # 分类实体
        │   │   │   └── TransactionRecord.kt # 交易记录实体
        │   │   └── repository/
        │   │       └── MoneyRepository.kt  # 数据仓库
        │   │
        │   ├── ui/                     # UI 层
        │   │   ├── component/          # 通用组件
        │   │   │   ├── BarChart.kt         # 柱状图
        │   │   │   ├── CategoryPicker.kt   # 分类选择器
        │   │   │   ├── CuteLizard.kt       # 小蜥蜴组件
        │   │   │   ├── DateRangeSelector.kt # 日期范围选择
        │   │   │   ├── DateTimePickerDialog.kt # 日期时间弹窗
        │   │   │   ├── NumberPad.kt        # 数字键盘
        │   │   │   └── PieChart.kt         # 饼图
        │   │   ├── navigation/         # 导航
        │   │   │   ├── AppNavigation.kt    # 导航图
        │   │   │   └── Screen.kt           # 路由定义
        │   │   ├── screen/             # 页面
        │   │   │   ├── add/
        │   │   │   │   └── AddTransactionScreen.kt  # 记账页
        │   │   │   ├── analysis/
        │   │   │   │   └── AnalysisScreen.kt        # 分析页
        │   │   │   ├── list/
        │   │   │   │   └── TransactionListScreen.kt # 明细页
        │   │   │   └── settings/
        │   │   │       └── SettingsScreen.kt        # 设置页
        │   │   ├── theme/              # 主题
        │   │   │   ├── Color.kt            # 颜色定义
        │   │   │   ├── Theme.kt            # 主题配置
        │   │   │   └── Type.kt             # 字体排版
        │   │   └── viewmodel/
        │   │       └── MainViewModel.kt    # 主 ViewModel
        │   │
        │   └── util/                   # 工具类
        │       ├── CsvExporter.kt          # CSV 导出
        │       ├── DateUtils.kt            # 日期工具
        │       └── NotificationHelper.kt   # 通知助手
        │
        └── res/                        # 资源文件
            ├── drawable/               # 图标资源
            │   ├── chameleon_48/72/96/144/192.png
            │   └── cute_chameleon.png
            ├── mipmap-hdpi/            # 启动图标（各分辨率）
            ├── mipmap-mdpi/
            ├── mipmap-xhdpi/
            ├── mipmap-xxhdpi/
            ├── mipmap-xxxhdpi/
            ├── values/
            │   ├── ic_launcher_background.xml
            │   ├── strings.xml
            │   └── themes.xml
            └── xml/
                ├── backup_rules.xml
                └── data_extraction_rules.xml
