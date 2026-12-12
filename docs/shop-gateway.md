# Shop gateway

This is how the owner charges a wallet from a payment gateway (درگاه پرداخت). The sandbox is not a bank and not a launch.

## Run the local shop

1. Start the stack as the README describes.
2. Leave `payment.gateway` unset, or set it to `iran-sandbox`.
3. Sign in as a customer and open `/app/topup`.
4. Enter an amount in rials. Starting the gateway does not credit the wallet.
5. Complete the procedure with status `OK` and the same rial amount. The wallet is charged once.
6. `PENDING`, `NOK`, `CANCELLED`, a wrong authority, or a different amount does not charge the wallet.
7. Spend the credited rials at checkout. Pack and ship stay human commands.

`AdminCredit` remains the operator command. It is not a درگاه. A customer top-up is not an admin credit.

## Add a company gateway

1. Add a module that depends on `gateway-spi` only. Do not depend on `wallet-service`.
2. Implement `PaymentGateway` with a new id.
3. Register that id in `GatewayConfiguration`. Do not edit `WalletLedger`.
4. `start` freezes the rial amount and returns a redirect. Do not multiply rials by 100. Do not store a card number.
5. `verify` returns `SUCCEEDED` only after the provider's server-side confirm. Pending, failed, and cancelled stay non-success.
6. The wallet calls `GatewayCharge`, which posts only when the verdict is `SUCCEEDED` and the frozen amount matches the stored intent.

A second country is the same port with another id. The ledger does not learn the company's name.
