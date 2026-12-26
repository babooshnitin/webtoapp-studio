directory(t('项目导航', 'Project directory', 'دليل المشاريع'), [
  { id: 'docs', title: t('使用文档', 'Documentation', 'التوثيق'), tag: 'WebToApp',
    url: 'https://github.com/babooshnitin/webtoapp-studio' + (locale === 'zh' ? 'zh/' : '') },
  { id: 'source', title: t('源代码', 'Source code', 'الكود المصدري'), tag: 'GitHub', url: 'https://github.com/babooshnitin/webtoapp-studio' },
  { id: 'versions', title: t('版本下载', 'Releases', 'الإصدارات'), tag: 'APK', url: 'https://github.com/babooshnitin/webtoapp-studio/releases' },
], true)
