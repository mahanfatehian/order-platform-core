# Shop gateway

This is how the owner charges a wallet from a payment gateway (درگاه پرداخت). The sandbox is not a bank and not a launch.

## Run the local shop

1. Start the stack as the README describes.
2. Leave `payment.gateway` unset, or set it to `iran-sandbox`.
3. At checkout, with a ship-to address chosen, choose **Pay this order through the gateway**.
4. Return from the gateway. The wallet charges only if verify succeeds. The order is placed only after that charge. Pack and ship stay human commands.
5. A pending, failed, cancelled, or mismatched return does not charge the wallet and does not place the order.
6. A company gateway is `iran-company`. Set `payment.gateway=iran-company` and `payment.iran.merchant-id`. A blank merchant id charges nothing. Override `confirm` to call that company's درگاه. Do not return succeeded unless the provider confirmed. Another country implements `PaymentGateway` with its own id. The ledger posts only IRR, minor unit 1, after `SUCCEEDED`.

`AdminCredit` remains the operator command. It is not a درگاه. A customer top-up is not an admin credit.

## Add a company gateway

1. Add a module that depends on `gateway-spi` only. Do not depend on `wallet-service`.
2. Implement `PaymentGateway` and a `GatewayAdapter` whose id is the company id.
3. Register that adapter as a Spring bean. Do not edit `WalletLedger`.
4. `start` freezes the rial amount and returns a redirect. Do not multiply rials by 100. Do not store a card number.
5. `verify` returns `SUCCEEDED` only after the provider's server-side confirm. Pending, failed, and cancelled stay non-success.
6. The wallet calls `GatewayCharge`, which posts only when the verdict is `SUCCEEDED` and the frozen amount matches the stored intent.

A second country is the same port with another id. The ledger does not learn the company's name.
