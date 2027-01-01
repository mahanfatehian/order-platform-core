# Tracks

Do the tracks in this order. A later track may start only when the previous track's exit test is green. Money is first because a shop that cannot take and return money is still a demo.

| Order | Track | Exit test |
| --- | --- | --- |
| 1 | [[05 Money track]] | Admin credits a wallet. Checkout spends it. Failure and cancel put the money back. No gateway binary in the repo. |
| 2 | [[C1 Catalog a merchant can run]] | A product with a picture and a merchant category can be created, found, and bought. Seed data is not required. |
| 3 | [[A1 Address on the order]] | An order stores the address that was current at checkout. Editing the profile later does not change that order. |
| 4 | [[N1 Receipts and status mail]] | The customer receives a mail at confirm, ship, deliver, fail, and refund. Repeating the event does not send a second mail. |
| 5 | [[S1 Ship to an address]] | Ship is rejected without a snapshotted address and a non-empty tracking reference. |
| 6 | [[R1 Return after delivery]] | A delivered order can be returned once. Stock comes back. The wallet is refunded once. |
| 7 | [[W6 Gateway port]] | A fake adapter can prove a top-up and an order payment. A mismatched amount posts nothing. |
| 8 | [[P1 Open the door]] | `DEMO_MODE=false` skips seed, the scratch restore reads the ledger row, and the saga returns stock and balance. Not a launch. |
| 9 | [[T1 Tax table]] | Checkout holds goods plus the IR rate. The order stores that rate. No tax authority. |
| 10 | [[K1 Carrier port]] | A carrier may reject a tracking reference. It cannot set status or write the wallet. |
| 11 | [[I1 Tax invoice]] | One invoice copies the order snapshot. A second issue writes nothing. No tax authority. |
| 12 | [[K2 Carrier handoff]] | Delivery can read the accepted reference. The handoff has no rate and no price. |
| 13 | [[D1 Public pages]] | Shop, terms, privacy, contact, and robots are public. No domain and no guest checkout. |
| 14 | [[N2 Receipt tax]] | The confirm mail states goods, tax, and charged rials. It does not multiply by 100. |
| 15 | [[I2 Invoice on the order]] | The order page shows the stored tax snapshot. No tax authority. |
| 16 | [[D2 Operator title]] | A public title cannot claim a ranking. Robots still disallow indexing. |
| 17 | [[Checkout tax quote]] | Checkout shows goods, tax, and the charged amount. A short balance includes the tax. |
| 18 | [[Customer invoice]] | The customer opens the invoice copied from the order. No tax authority. |
| 19 | [[Order payment capture]] | A verified order payment captures the matching hold once. It does not set order status. |
| 20 | [[Tax desk]] | An administrator reads and sets the IR basis-point rate. A missing row is 0. An order that stored 0 stays 0. |
| 21 | [[Packing slip]] | Warehouse can read the order snapshot. The slip does not pack and does not name a carrier price. |
| 22 | [[Stock receipt journal]] | An administrator reads receipts newest first. The list does not change quantity or reserved quantity. |
| 23 | [[Open holds]] | A customer sees only their open holds, labeled unavailable. The list does not spend them again. |
| 24 | [[Delivery handoff sheet]] | Delivery can read the stored address and tracking reference. The sheet does not ship and adds no rate. |
| 25 | [[Return queue]] | Warehouse sees requested returns oldest first. Reading the queue does not refund. The customer sees the recorded return. |
| 26 | [[Mail desk]] | An administrator lists mail sends and retries failed ones. A failed send does not roll back the order or the wallet. A replayed event id stays one row. |
| 27 | [[Reconciliation desk]] | An administrator reads open holds. The read does not move money. The scheduled job is the mutator. A blocked capture stays held. |
| 28 | [[Reprint packing slip]] | Warehouse can reprint a packaged order's slip. The queue stays confirmed. The slip does not pack or ship. |
| 29 | [[Tax rate history]] | An administrator reads IR rate changes newest first. The same rate writes nothing. An order snapshot is not rewritten. |
| 30 | [[Invoice copies]] | An administrator reads invoice copies. A copy repeats stored rials. It does not issue and does not name a tax authority. |
| 31 | [[Carrier rejections]] | An administrator reads carrier rejections. A rejection has a reference and a reason. It has no rate and no price. |
| 32 | [[Mail kinds]] | An administrator reads sent and failed counts for each fact kind. The page has no body. Reading does not retry. |
| 33 | [[Low stock]] | An administrator reads products at or below five available units. The read does not change quantity. |
| 34 | [[Missing pictures]] | An administrator reads active products with no picture. The read does not upload one. |
| 35 | [[Status history desk]] | An administrator reads status changes newest first. The read does not change an order. |
| 36 | [[Fulfillment gaps]] | An administrator reads open orders missing a street or a city. The read does not ship. |
| 37 | [[Operator readiness]] | An administrator reads the gap counts together. The page does not move money and does not claim a launch. |
| 38 | [[Operator desks]] | The sidebar and the desk map list the reads. Opening the map does not move money, receive stock, or ship. |
| 39 | [[Public shelf]] | The public shop shows active products and the merchant notice. Buying still requires a sign-in. A ranking claim is refused. |
| 40 | [[Shop hours]] | A shop names the days it takes orders and how many days a return stays open. A closed day does not charge. A product with no picture stays off the public shelf. |
| 41 | [[Return snapshot]] | Checkout copies the return window onto the order. A later shop edit does not rewrite it. Delivery records the time once. A closed window does not refund. |
| 42 | [[Order rules]] | A shop may set a minimum goods amount and a maximum units-per-line. Zero turns the rule off. A short cart or an over-cap line is not charged. Customer prices are shown in rials. |
| 43 | [[Buy again]] | A past order can return pictured, in-stock lines to the cart. A missing picture is skipped. Nothing is charged. The wallet page names each entry and does not post one. |
| 44 | [[Checkout sheet]] | Checkout stores the rial sheet the shopper was shown. A short wallet, a closed day, a bare product, or a short cart cannot be placed. Saving the sheet does not charge. The order page prints a receipt that does not change the order. |
| 45 | [[Courier note]] | Checkout can store a courier note. A card-like note is refused. The order keeps the note it stored. The receipt, packing slip, and delivery sheet show it and do not charge. |
| 46 | [[Closure dates]] | An administrator records a date the shop takes no orders. That date does not charge, even on an open weekday. Reading the list does not charge. |
| 47 | [[Price journal]] | An administrator reads price changes newest first. The same price writes nothing. Reading does not change the price. An order is not rewritten. |
| 48 | [[Shop questions]] | A customer leaves a question once per client token. An administrator replies once. The reply does not change the order or the wallet. |
| 49 | [[Saved shelf]] | A customer saves a pictured active product without charging. Saving does not add it to the cart. Reading does not save inventory. |
| 50 | [[Checkout sheet desk]] | An administrator reads saved checkout sheets newest first. Reading does not place an order and does not charge. |
| 51 | [[Restock watch]] | A signed-in customer watches a pictured out-of-stock product once. Watching does not receive stock or charge. Reading the queue does not receive stock. |
| 52 | [[Shelf place]] | An administrator stores a bin code. The same code writes nothing. A price word is refused. Reading does not change quantity. |
| 53 | [[Care line]] | An administrator stores how to keep a product. A card number is refused. A hidden product is not shown. Reading does not change the price. |
| 54 | [[Pack note]] | Warehouse stores one note on a confirmed or packaged order. The same note writes nothing. Storing it does not pack, ship, or charge. |
| 55 | [[Delivery attempt]] | Delivery records an attempt on a shipped order, at most three. Recording does not change status and does not charge. |
| 56 | [[Parcel count]] | Warehouse stores how many parcels a packaged order was split into, from one to four. The same count writes nothing. A second different count is refused. Storing or reading does not ship and does not charge. |
| 57 | [[Product weight]] | An administrator stores a product weight in grams. A price word is refused. The same weight writes nothing. A hidden product is not shown. Reading does not change the price or the stock. |
| 58 | [[Damage report]] | The customer who owns a delivered order reports damage once. A card number is refused. The same reason writes nothing. Reporting or reading does not refund and does not change status. |
| 59 | [[Shift note]] | Warehouse stores one handover note for a date that is not in the future. The same note writes nothing. A card number is refused. Storing or reading does not pack, ship, or charge. |
| 60 | [[Reorder point]] | An administrator stores how many available units should prompt a reorder. A price word is refused. The same number writes nothing. Reading the short list does not change quantity. |
| 61 | [[Box size]] | Warehouse stores small, medium, or large on a packaged order. A price word is refused. The same size writes nothing. A second different size is refused. Storing or reading does not ship and does not charge. |
| 62 | [[Warranty days]] | An administrator stores how many days a product is covered, from 0 to 365. Zero means no warranty is stated. A price word is refused. The same number writes nothing. A hidden product is not shown. Reading does not change the price or the stock. |
| 63 | [[Gift note]] | The customer who owns a confirmed order stores one gift note. A card number is refused. The same note writes nothing. Storing or reading does not charge and does not change status. |
| 64 | [[Pickup code]] | Warehouse stores a four-digit pickup code on a packaged order. A card number is refused. The same code writes nothing. A second different code is refused. Storing or reading does not ship and does not charge. |
| 65 | [[Shelf label]] | An administrator stores a short shelf label. A price word or a card number is refused. The same label writes nothing. A hidden product is not shown. Reading does not change the price or the stock. |
| 66 | [[Quiet hour]] | An administrator stores the evening hour, from 16 to 21, after which delivery should not knock. A price word is refused. The same hour writes nothing. Reading does not ship and does not charge. |
| 67 | [[Preparation days]] | An administrator stores how many days the warehouse needs before a product can leave, from 0 to 14. Zero means no preparation is promised. A price word is refused. The same number writes nothing. A hidden product is not shown. Reading does not change the price or the stock. |
| 68 | [[Door code]] | The customer who owns a confirmed order stores one building code of 2 to 8 letters or digits. A card number is refused. The same code writes nothing. A second different code is refused. Delivery can read it. Storing or reading does not ship and does not charge. |
| 69 | [[Open hour]] | An administrator stores the morning hour, from 7 to 11, when the warehouse starts packing. A price word is refused. The same hour writes nothing. Reading does not pack and does not charge. |
| 70 | [[Ask-for name]] | Delivery stores one name to ask for on a shipped order. A card number is refused. The same name writes nothing. A second different name is refused. Storing or reading does not deliver and does not charge. |

## Already written inside the money track

[[W0 Decisions]] through [[W8 Production gate]] stay. W8 is the money-track check, not the shop opening. The shop opening is [[P1 Open the door]].

## Parallel work that is still forbidden

Do not build a carrier client, a tax table, or a real درگاه while the money track is open. Those wait for the port and the exit tests above.
