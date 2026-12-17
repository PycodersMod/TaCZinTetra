# TaCZinTetra

## 支持目标

<table>
<thead>
<tr><th>Loader</th><th>Minecraft</th></tr>
</thead>
<tbody>
<tr><td><a href="forge/">Forge</a></td><td><a href="forge/1.20.1/">1.20.1</a></td></tr>
</tbody>
</table>

将 TaCZ 枪械与 Tetra 模块化装备组合，提供相应兼容支持。

## 工程结构

可构建项目位于 [forge/1.20.1/](forge/1.20.1/)。仓库共享元数据保留在根目录。

## 构建

请进入目标目录并运行 Gradle Wrapper。

Windows PowerShell：

```powershell
cd forge/1.20.1
.\gradlew.bat clean build
```

Linux/macOS：

```sh
cd forge/1.20.1
./gradlew clean build
```

## 枪身渲染探针

在 `forge/1.20.1` 目录运行客户端探针。每次选择一种枪身类型；支持 `pistol`、`rifle`、`machine_gun`、`shotgun`、`sniper`：

```sh
./gradlew runClient -PtitAutomation=true -PtitBodyVisualProbe=true -PtitBodyVisualFamily=pistol
```

Windows PowerShell：

```powershell
.\gradlew.bat runClient -PtitAutomation=true -PtitBodyVisualProbe=true -PtitBodyVisualFamily=pistol
```

将末尾类型依次替换为上述五个值，并分别启动、退出客户端。日志应包含 `BODY_VISUAL_PROBE_ROUTE` 的枪械/显示 ID、模型与纹理解析状态，以及 `BODY_VISUAL_PROBE_CAPTURED` 的截图路径。以实际截图核对枪身外观；资源解析成功本身不等于画面已验收。若传入不支持的类型，Gradle 会在启动前报错。
