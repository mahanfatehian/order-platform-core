# Copy a gateway

A shop keeps this repository. The only class a company replaces is a `PaymentGateway`.

Copy `gateway-example`. Depend on `gateway-spi` only. Do not depend on `wallet-service`. Override `confirm` so `SUCCEEDED` is returned only after that company's server confirms the frozen rial amount. The browser amount is ignored. Pending, failed, and cancelled do not charge the wallet and do not place an order.

`ShopExtension.mayPost` is the same gate the ledger uses: succeeded, `IRR`, minor unit 1.
