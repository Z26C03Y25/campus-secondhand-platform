# 支付宝沙箱

在支付宝开放平台创建沙箱应用后，为独立的后端验收环境设置以下变量。密钥仅存放在后端运行环境。

| 变量 | 内容 |
| --- | --- |
| CAMPUS_ALIPAY_SANDBOX_ENABLED | true |
| CAMPUS_ALIPAY_APP_ID | 沙箱应用 AppID |
| CAMPUS_ALIPAY_APP_PRIVATE_KEY | 应用私钥 |
| CAMPUS_ALIPAY_PUBLIC_KEY | 支付宝公钥 |
| CAMPUS_ALIPAY_RETURN_URL | 浏览器可访问的订单回跳地址，例如 http://127.0.0.1:5173/profile |

如使用 Compose，在本机覆盖配置中为 api 服务注入这些变量。买家下单后进入「我的订单」并选择支付宝沙箱支付，使用沙箱买家账号付款。回到订单页查看状态，必要时点「核验沙箱支付」。支付成功后可确认收货。
