# 贡献指南

感谢你关注并参与本项目。

## 提交 Issue
提交 Issue 时请包含：
1. 运行环境（操作系统、JDK、MySQL 版本）
2. 问题复现步骤
3. 期望结果与实际结果
4. 报错日志或截图

## 提交 Pull Request
1. Fork 本仓库并创建新分支
2. 完成修改并在本地运行验证
3. 提交信息建议使用 feat:、fix:、docs: 等前缀
4. 发起 Pull Request，说明修改内容和测试情况

## 代码规范
- 保持 Dao、Model、Util、View 包结构
- 不要提交 src/db.properties、.idea/、out/、*.iml
- 数据库操作使用 PreparedStatement
- 新增功能请补充必要注释

## 文档更新
功能或运行方式变化时，请同步更新 README.md。