# 🛒 新蜂商城 — 项目指南

> 这是一个 **Android 电商 App** 实训项目。用 **Java** 写的手机端 + 用 **Spring Boot** 写的后端。  
> 相当于一个简化版的淘宝/京东，可以浏览商品、加购物车、下单、地址管理、搜索等等。

---

## 📱 项目是怎么回事

简单说，这个项目分成两半：

1. **手机 App（Android 端）** — 你打开模拟器看到的界面，用 Java 写的
2. **后端服务器（Spring Boot）** — 在电脑上跑的一个小服务，负责提供数据

App 和服务器之间通过 **HTTP 请求** 通信，就像浏览器访问网站一样。  
App 说"给我首页数据"，服务器就返回 JSON 格式的商品信息，App 再显示出来。

```
[ 你手机上的 App ]  --- 网络请求 --->  [ 电脑上的后端服务器 ]
                    <--- JSON 数据 ---
```

---

## 🚀 怎么把项目跑起来

### 第一步：确保环境没问题

你的电脑需要装好这些东西：

- **JDK 21**（Java 开发工具包）— 我们用的路径是 `E:\jdk`
- **Android SDK** — 我们用的路径是 `E:\AndroidDev\Sdk`
- **Android 模拟器** — 用 Android Studio 自带的就行

### 第二步：启动后端

打开终端（PowerShell 或 CMD），在项目根目录下执行：

```bash
.\backend\gradlew.bat -p backend bootRun
```

看到 `Started NewbeeMallApplication` 就说明成功了。  
后端地址：`http://localhost:28019/mallapi/api/v1/`

> ⚠️ **后端必须先启动**，否则 App 打开后看不到数据！

### 第三步：编译并安装 App

新开一个终端：

```bash
.\gradlew clean assembleDebug
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

在模拟器上找到「新蜂商城」图标，点击打开就行了。

---

## 📂 项目文件怎么看

### App 端（`app/` 目录）

```
app/src/main/java/com/newbee/mall/
│
├── model/bean/          ← 数据模型，比如 Goods(商品)、Order(订单)、Address(地址)
├── network/             ← 网络请求，负责跟后端通信
│   └── HttpClient.java  ← 核心：所有网络请求都走这里
├── ui/                  ← 所有页面都在这里
│   ├── home/            ← 首页
│   ├── category/        ← 商品分类
│   ├── cart/            ← 购物车
│   ├── product/detail/  ← 商品详情页
│   ├── product/list/    ← 商品列表（搜索结果显示在这里）
│   ├── order/create/    ← 下单确认页
│   ├── order/list/      ← 我的订单列表
│   ├── order/detail/    ← 订单详情
│   ├── address/list/    ← 收货地址列表
│   ├── address/edit/    ← 新增/编辑地址
│   ├── search/          ← 搜索页
│   ├── login/           ← 登录/注册
│   ├── user/            ← 个人中心
│   └── about/           ← 关于我们
└── util/                ← 工具类（SharedPreferences、图片加载、本地数据等）
```

```
app/src/main/res/
├── layout/              ← 所有界面的布局文件（XML）
├── drawable/            ← 图标、背景、商品图片
└── navigation/          ← 底部导航栏的配置
```

### 后端（`backend/` 目录）

```
backend/src/main/java/com/newbee/mall/controller/
│
├── IndexController.java      ← 首页接口（轮播图、商品数据）
├── CategoryController.java   ← 分类接口（三级分类树）
├── GoodsController.java      ← 商品接口（详情、搜索）
├── CartController.java       ← 购物车接口（增删改查）
├── AddressController.java    ← 地址接口（省市区管理）
├── OrderController.java      ← 订单接口（创建、取消、支付、收货）
└── UserController.java       ← 用户接口（登录、注册）
```

**数据是硬编码的**，没有连接数据库。所有商品、分类数据都写在 Java 代码里。  
好处是简单直接，不需要安装 MySQL 等数据库。

---

## 🔌 App 怎么跟后端通信

App 和后端都在你的电脑上，但模拟器是一个"虚拟机"，需要通过 `10.0.2.2` 这个特殊 IP 来访问你电脑上的服务。

这个配置在 `app/src/main/java/com/newbee/mall/util/Constants.java` 里：

```java
BASE_URL = "http://10.0.2.2:28019/mallapi/api/v1/";   // 后端 API 地址
IMG_BASE_URL = "http://10.0.2.2:28019/mallapi";         // 图片地址
```

所有网络请求都通过 `HttpClient.java` 发出去，使用的是 Java 自带的 `HttpURLConnection`（实训要求，不能用 OkHttp 等第三方库）。

---

## 📱 功能介绍

### 🏠 首页
打开 App 看到的就是首页。从上到下：搜索框 → 轮播图 → 分类入口 → 热销商品 → 新品推荐。

### 🗂️ 分类
底部导航第二个 Tab。左边是一级分类（比如「家电数码手机」），右边是二级和三级分类。  
**点击任何一个三级分类，会跳到商品列表页**，只显示这个分类下的商品。

### 🛍️ 商品
- 商品列表：2 列网格展示，支持按「推荐 / 新品 / 价格」排序
- 商品详情：轮播图、价格、介绍，"加入购物车"和"立即购买"按钮

### 🛒 购物车
底部导航第三个 Tab。可以对商品勾选、改数量、删除，然后点"结算"下单。

### 📦 订单
- 下单后生成订单，状态是「待付款」
- 5 分钟倒计时，超时自动取消
- 点击支付 → 待发货 → 5 分钟后自动变已发货 → 确认收货 → 完成

### 📍 地址
可以增删改地址，省市区三级联动选择，默认地址只能设一个。

### 🔍 搜索
支持关键词搜索（匹配商品名、介绍、标签），有搜索历史记录。

---

## ⚡ 做过哪些性能优化

| 做了什么 | 为什么 |
|----------|--------|
| 后端日志从 DEBUG 改成 WARN | 之前每次请求输出上千行日志，启动要 5 秒，现在 3 秒 |
| 网络超时从 10 秒改成 5 秒 | 网络不好时不用等那么久 |
| 用线程池代替 new Thread() | 避免频繁创建销毁线程，操作更流畅 |
| Glide 磁盘+内存缓存 | 图片加载一次后不用重复下载 |
| Toast 去重 | 防止快速操作时弹出一堆 Toast 卡住界面 |
| 搜索防重入 | 防止快速点击搜索发多个请求 |

---

## 🔧 常见问题

**Q: App 打开黑屏/闪退？**  
A: 检查后端是否启动了。后端必须先跑起来。

**Q: 图片不显示？**  
A: 正常现象。图片来源是远程服务器，本地后端没有存图片。功能不影响。

**Q: 怎么修改后端数据（商品、分类等）？**  
A: 打开对应的 Controller 文件，找到 `addGoods()` 或分类数据的代码，直接改就行，重启后端生效。

**Q: 怎么连真机测试？**  
A: 把 `Constants.java` 中的 `10.0.2.2` 改成你电脑的局域网 IP（比如 `192.168.x.x`），确保手机和电脑在同一网络。

---

## 👥 开发团队

刘子豪、刘晓彤、宋国超、吕笑博、刘方超
