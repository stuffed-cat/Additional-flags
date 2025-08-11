# 离线构建策略 (Minecraft NeoForge 1.20.1)

本项目当前首次构建失败原因: 无法下载 Gradle 分发包与远程依赖 (UnknownHostException)。离线构建需要两个层面:
1. Gradle 自身分发包缓存
2. 依赖 (NeoForge / Minecraft / 其它库) 的 Maven 缓存

## 总体思路
在一台可联网机器上完成一次联网预热(或使用脚本批量预下载)，然后拷贝缓存到离线环境。离线环境中执行 `./gradlew --offline compileJava` / `runClient` 即可。

---
## 1. 预下载 Gradle 分发包
联网机器执行 (版本与 `gradle/wrapper/gradle-wrapper.properties` 中一致: 8.14.3):
```
./gradlew --version
```
执行完成后, 分发包会位于:
```
~/.gradle/wrapper/dists/gradle-8.14.3-bin/<哈希>/gradle-8.14.3
```
可以复制其上级目录的 ZIP 缓存 `gradle-8.14.3-bin.zip`，也可直接整个 `gradle-8.14.3-bin` 目录。

### 可选: 将分发包放入仓库以完全脱离外网
1. 将 `gradle-8.14.3-bin.zip` 复制到项目: `gradle/wrapper/gradle-8.14.3-bin.zip`
2. 修改 `gradle/wrapper/gradle-wrapper.properties` (或创建一个离线专用文件) 中:
```
# 原: distributionUrl=https\://services.gradle.org/distributions/gradle-8.14.3-bin.zip
distributionUrl=gradle-8.14.3-bin.zip
```
Gradle Wrapper 会先尝试相对路径文件, 不再访问公网。
(保持原有注释方便恢复)

> 不建议默认提交修改, 以免污染上游; 可在离线分支中操作。

---
## 2. 预热 Maven 依赖缓存
联网机器中在项目根目录执行一次:
```
./gradlew --refresh-dependencies compileJava
```
完成后相关依赖存放在 `~/.gradle/caches/` 及 `~/.m2/repository` (如果你额外使用 Maven 本地仓库)。核心包含:
- NeoForge / Forge 工件
- Minecraft 依赖 (client / server jars, mappings)

### 拷贝到离线机
将以下目录整体复制到离线机同样路径 (保持用户目录结构):
- `~/.gradle/caches` (全部)
- `~/.gradle/wrapper/dists/gradle-8.14.3-bin` (如果未采用项目内 Zip 方案)

> 如果用户不同, 可以把这些目录打包后在离线机解压到对应用户的 `~/.gradle/` 目录。

---
## 3. 使用本地仓库镜像 (可选增强)
若担心未来添加依赖, 可在联网机额外建立一个平铺镜像:
```
mkdir -p repo-mirror
```
然后在 `settings.gradle` 中添加 (离线分支):
```groovy
pluginManagement {
    repositories { mavenLocal(); maven { url = uri('../repo-mirror') }; gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositories { mavenLocal(); maven { url = uri('../repo-mirror') } }
}
```
接着通过一次联网构建 + 复制 `~/.gradle/caches/modules-2/files-*` 中需要的 jar 到镜像 (可写脚本, 复杂度较高, 通常直接复制 gradle cache 已足够)。

---
## 4. 离线构建命令
确认缓存已经复制后, 在离线机项目根目录:
```
./gradlew --offline compileJava
# 客户端测试
./gradlew --offline runClient
```
`--offline` 会阻止网络请求, 若有缺失依赖会立即报错, 便于你回到联网机补齐。

---
## 5. 常见问题
| 问题 | 说明与处理 |
|------|-------------|
| 仍然尝试访问 services.gradle.org | 确认 gradle-wrapper.properties 是否仍指向 https URL 且 wrapper 缓存未复制; 或启用本地 zip 方案 |
| 缺少某个 forge/neoform/mappings jar | 说明缓存未完整复制; 在联网机删除对应缓存后重新构建以找到确切依赖再复制 |
| Java 版本不符 | 确保离线机已安装 Java 17 (或使用 `sdkman` / `jabba` 预装) |

---
## 6. 快速核对脚本示例
在联网机执行生成一个最小可转移包:
```bash
#!/usr/bin/env bash
set -euo pipefail
GRADLE_VER=8.14.3
PKG_DIR=offline-pack
rm -rf "$PKG_DIR" && mkdir -p "$PKG_DIR"
# 触发构建缓存
./gradlew --refresh-dependencies compileJava || true
# 打包 wrapper 分发
cd ~/.gradle/wrapper/dists
ZIP_PATH=$(find . -maxdepth 3 -type f -name "gradle-${GRADLE_VER}-bin.zip" | head -n1)
cd -
cp "~/.gradle/wrapper/dists/${ZIP_PATH}" "$PKG_DIR/gradle-${GRADLE_VER}-bin.zip"
# 打包 caches (体积较大, 可按需裁剪)
cp -a ~/.gradle/caches "$PKG_DIR/gradle-caches"
# 输出说明
cat > "$PKG_DIR/README.txt" <<EOF
解压后:
1. 将 gradle-${GRADLE_VER}-bin.zip 放到 项目 gradle/wrapper/ (或对应路径) 并修改 distributionUrl
2. 将 gradle-caches 目录合并到离线机 ~/.gradle/caches
EOF
```

---
## 7. 最小变更策略总结
1. 不修改仓库 -> 只复制用户主目录缓存 (推荐)
2. 修改 wrapper 使用本地 zip -> 完全隔离服务依赖
3. 搭建镜像/企业制品库 (Nexus/Artifactory) -> 大规模团队可选

---
## 8. 验证离线完整性
在离线机执行:
```
./gradlew --offline help
```
若输出正常 (无网络错误) 即离线环境准备成功。

---
如需我直接为你添加离线分支配置或脚本, 告诉我接着做哪些即可。
