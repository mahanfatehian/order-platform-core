# Shop hours

A merchant names the days that accept a new order, and how many days after delivery a return may be requested. A closed day does not place an order and does not charge a wallet. A product with no picture stays off the public shelf. This is not a launch.

## Build

- `open_days` is a canonical `MON,TUE,...` list. A missing value stays open every day. An empty saved value is closed all week.
- `return_days` is 0 to 30. Zero means the shop does not take a return. The default is 30.
- Checkout review and checkout create both refuse a closed day before any order is created.
- The public shelf omits an active product that has no picture. The missing-pictures desk still lists it.
- A purchase sheet quotes goods, tax, and charged rials. It ignores a browser amount. It does not charge.

## Out of scope

A real payment provider, a second currency, guest checkout, or a ranking claim.
