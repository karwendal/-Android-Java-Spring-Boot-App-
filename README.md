# 新蜂商城 (newbee-mall) Android 应用

基于 Android 原生 Java + Spring Boot 的电商 App 实训项目。

## 项目结构

```
newbee-mall-vue3-app-main/
├── app/                              # Android 前端
│   ├── src/main/java/com/newbee/mall/
│   │   ├── model/bean/               # 数据模型
│   │   ├── network/                  # 网络层 (HttpClient, ApiHelper)
│   │   ├── ui/                       # 页面 (home/category/cart/product/order/address/search/login/user)
│   │   └── util/                     # 工具类
│   ├── src/main/res/
│   │   ├── layout/                   # 布局文件 (25个)
│   │   ├── drawable/                 # 图标/背景/商品图
│   │   ├── navigation/nav_graph.xml  # 底部导航路由
│   │   └── menu/bottom_nav_menu.xml  # 导航菜单
│   └── build.gradle
├── backend/                          # Spring Boot 后端
│   └── src/main/java/com/newbee/mall/
│       ├── controller/               # 7个API控制器
│       ├── model/ApiResponse.java
│       └── config/CorsConfig.java
└── gradlew
```

### Java 页面模块

| 目录 | 文件 | 功能 |
|------|------|------|
| `ui/home/` | HomeFragment.java | 首页 (轮播图/商品列表/分类入口) |
| `ui/category/` | CategoryFragment.java | 分类页 (三级分类树, 左右联动) |
| `ui/cart/` | CartFragment.java, CartAdapter.java | 购物车 (增删改查/结算) |
| `ui/product/detail/` | ProductDetailActivity.java | 商品详情 (轮播/加入购物车/立即购买) |
| `ui/product/list/` | ProductListActivity.java | 商品列表 (搜索/排序/2列网格) |
| `ui/search/` | SearchActivity.java | 搜索页 (搜索框/历史记录) |
| `ui/order/create/` | CreateOrderActivity.java | 创建订单 (选地址/确认商品) |
| `ui/order/list/` | OrderActivity.java | 订单列表 (全部/待付款/待发货/已完成) |
| `ui/order/detail/` | OrderDetailActivity.java | 订单详情 (取消/支付/确认收货) |
| `ui/address/list/` | AddressActivity.java | 地址列表 |
| `ui/address/edit/` | AddressEditActivity.java | 地址编辑 (省市区联动) |
| `ui/login/` | LoginActivity.java | 登录/注册 |
| `ui/user/` | UserFragment.java | 个人中心 |
| `ui/about/` | AboutActivity.java | 关于我们 |
| `ui/setting/` | SettingActivity.java | 设置 |

### XML 布局文件

| 文件 | 说明 |
|------|------|
| `activity_main.xml` | 主页面 (底部导航 + Fragment容器) |
| `fragment_home.xml` | 首页布局 (轮播/商品区域/分类网格) |
| `fragment_category.xml` | 分类页 (左右联动) |
| `fragment_cart.xml` | 购物车 (列表/空态/结算栏) |
| `fragment_user.xml` | 个人中心 |
| `activity_product_detail.xml` | 商品详情 (轮播/价格/按钮) |
| `activity_product_list.xml` | 商品列表 (搜索框/Tab排序/网格) |
| `activity_search.xml` | 搜索页 |
| `activity_order.xml` | 订单列表 (Tab切换) |
| `activity_order_detail.xml` | 订单详情 |
| `activity_create_order.xml` | 创建订单 (地址/商品确认) |
| `activity_address.xml` | 地址列表 |
| `activity_address_edit.xml` | 地址编辑 (省市区三级联动) |
| `activity_login.xml` | 登录/注册 |
| `activity_about.xml` | 关于我们 (团队/技术栈/统计) |
| `activity_setting.xml` | 设置 |
| `item_goods.xml` | 商品卡片 (列表项) |
| `item_cart.xml` | 购物车条目 |
| `item_order.xml` | 订单条目 |
| `item_address.xml` | 地址条目 |
| `item_banner.xml` | 轮播图条目 |
| `item_category_left.xml` | 分类左侧条目 |
| `item_home_category.xml` | 首页分类网格条目 |
| `layout_product_action_bar.xml` | 商品页顶部栏 |
| `view_simple_toolbar.xml` | 自定义 Toolbar |
| `nav_graph.xml` | 底部4个Tab导航路由 |
| `bottom_nav_menu.xml` | 底部导航菜单 |

### 后端 API 控制器

| 文件 | 接口 | 说明 |
|------|------|------|
| IndexController | GET /index-infos | 首页数据 |
| CategoryController | GET /categories | 三级分类 (6个一级/15个二级/41个三级) |
| GoodsController | GET /goods/detail, /search | 商品详情/搜索 (49个商品) |
| CartController | GET/POST/PUT/DELETE /shop-cart | 购物车 CRUD |
| AddressController | GET/POST/PUT/DELETE /address | 地址管理 |
| OrderController | POST /saveOrder, GET/PUT /order | 订单管理 |
| UserController | POST /login, /register, GET /info | 用户 |

## 技术栈

| 层级 | 技术 |
|------|------|
| Android 前端 | Java, HttpURLConnection, Glide, Gson, RecyclerView |
| 后端 | Spring Boot 2.7.18, JDK 21 |
| 数据格式 | JSON RESTful API |
| 构建工具 | Gradle 8.11.1 |
| 线程模型 | Android: 4线程池; 后端: Tomcat 线程池 |

## 快速开始

### 环境要求

- JDK 21+ / Android SDK (API 34) / Android 模拟器或真机

### 1. 启动后端

```bash
.\backend\gradlew.bat -p backend bootRun
# 访问 http://localhost:28019/mallapi/api/v1/
```

### 2. 编译安装 App

```bash
.\gradlew clean assembleDebug
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

### 3. 网络配置

模拟器通过 `10.0.2.2` 访问宿主机，配置在 [`Constants.java`](app/src/main/java/com/newbee/mall/util/Constants.java)：

```java
BASE_URL = "http://10.0.2.2:28019/mallapi/api/v1/";
IMG_BASE_URL = "http://10.0.2.2:28019/mallapi";
```

> Token: `8ddcff3a80f4189ca1c9d4d902c3c909`

## 功能模块

| 模块 | 功能点 |
|------|--------|
| 首页 | 轮播图自动滚动 / 热销·新品·推荐三栏 / 分类入口网格 |
| 分类 | 6个一级分类, 41个三级分类 / 左右联动 / 点击分类筛选商品 |
| 商品 | 49个商品覆盖16个品类 / 2列网格 / 推荐·新品·价格排序 / 详情页 |
| 购物车 | 单选·全选·增减·删除 / 后端同步 / 空态跳首页 / 结算 |
| 订单 | 创建订单 / 全部·待付款·待发货·已发货·已完成 / 5分钟倒计时 / 自动流转 / 取消·支付·确认收货 |
| 地址 | 省市区三级联动 / 默认地址互斥 / 手机号11位校验 / CRUD |
| 搜索 | 历史记录 / 模糊匹配(名称·介绍·标签) / 防重复搜索 |
| 用户 | 登录·注册 / 昵称·签名 / 个人中心 |
| 关于 | 项目简介·技术栈·功能统计 / 开发团队 |

## 开发团队

刘子豪、刘晓彤、宋国超、吕笑博、刘方超

## 性能优化

| 优化项 | 说明 |
|--------|------|
| 后端日志 | DEBUG → WARN，启动 ~5s → ~3s |
| 线程池 | 4线程池替代 `new Thread()` |
| 网络超时 | 10s → 5s |
| HTTP keep-alive | 连接复用 |
| Glide | 磁盘+内存双缓存，共享 RequestOptions |
| Toast | 单例模式防堆积 |
| 搜索 | 防重入锁 |

## 实训约束

- 网络请求必须使用 `HttpURLConnection`
- 图片相对路径拼接 `IMG_BASE_URL` 前缀
