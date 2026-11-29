# 模块

模块让你在不改系统分区的前提下改动一个已 root 的系统：它是个 ZIP，把文件装进
`/data/adb/modules`，开机时再叠到真实路径上。这套机制从 Magisk 时代沿用至今，
XenonSU 完全保持兼容。

## 安装

安装 → **选择文件并修补** 同时接受内核镜像和模块 ZIP，安装界面按文件类型自己选动作，
不需要你另外选一次。模块安装完成后不需要重启就会被记录，但它挂载的文件要重启后才出现。

新装模块默认是启用的。如果开机后系统起不来，进 recovery 删掉对应目录即可——见
[救砖](/zh/guide/faq)。

## 目录结构

```
/data/adb/modules/<id>/
├── module.prop          # id、name、version、author、description
├── post-fs-data.sh      # 在 post-fs-data 阶段运行，阻塞
├── service.sh           # 开机完成后较晚运行
├── system/              # 通过 overlay 叠加到 /system
└── disable              # 存在即停用该模块
```

`post-fs-data.sh` 在 `/data` 挂载后、系统服务启动前执行，会阻塞开机流程，所以只能放
必须抢先完成的事。`service.sh` 在所有服务起来之后运行，绝大多数的初始化放这里就够了。

## 元模块

`module.prop` 里带 `metamodule=1` 的模块会接管所有其他模块的挂载。同一时间只能有一个元模块
生效，装第二个会替换掉第一个。卸载元模块前 XenonSU 会警告——其他所有模块都依赖它。

需要改动 `/system` 的模块必须有元模块才能工作，因为 LKM 模式本身不提供 overlay 挂载。

## 模块 Web 界面

模块可以自带 WebUI：管理器用 WebView 打开 `webroot/index.html`。XenonSU 的 WebUI 走同一套
KSU JavaScript 桥，所以自带 WebUI 的模块不用改就能用。

## 卸载

在模块页里卸载。文件要到下次重启才真正消失——在那之前模块仍在工作，因为挂载已经建立好了。
想立刻停用它，新建一个 `disable` 文件然后重启。
