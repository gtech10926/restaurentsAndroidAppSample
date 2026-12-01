# Architecture

Single-module Android app, Kotlin + Jetpack Compose (Material 3), MVVM with unidirectional data flow.

```
app/src/main/java/com/gtech/samplefood/
├── SampleFoodApplication.kt        Creates the AppContainer
├── MainActivity.kt             Splash API, edge-to-edge, sets AppRoot
├── di/AppContainer.kt          Manual DI: database, DataStore, repositories, app scope
├── domain/                     Pure Kotlin — no Android dependencies
│   ├── model/                  FoodItem, Category, CartLine, Order, OrderStatus, Coupon, Address…
│   ├── repository/             Repository interfaces (Menu, Cart, Order, Favourites, Address, Notification, Session)
│   └── usecase/                PriceCalculator, CouponValidator, CheckoutValidator, AddressValidator,
│                               MenuFilter, ReorderUseCase
├── data/
│   ├── mock/MockData.kt        THE central source of demo content (menu, coupons, banners, customer…)
│   ├── mock/DemoSeeder.kt      Seeds sample orders/addresses/notifications on first launch & on reset
│   ├── local/                  Room entities + DAOs + AppDatabase, DataStore prefs, mappers
│   └── repository/             Repository implementations
└── ui/
    ├── theme/                  BrandColors (derived from BrandConfig.Palette), typography (DM Serif Display + Plus Jakarta Sans), Dimens, shapes
    ├── components/             Reusable UI: food cards, buttons, stepper, veg indicator, dialogs, skeletons…
    ├── common/                 ViewModel factory, activity-scoped ShopViewModel, CompositionLocals
    ├── navigation/             Routes, NavHost (AppRoot), bottom bar + floating cart bar
    └── screens/<feature>/      One package per feature: Screen composables + ViewModel
```

## Data flow

```
Room / DataStore / MockData ──Flow──▶ Repository ──Flow──▶ ViewModel (combine → StateFlow<UiState>)
                                                                 │
                         user intent (fun onX()) ◀── Composable ◀┘ collectAsStateWithLifecycle()
```

* **State**: every screen exposes one immutable `UiState` via `StateFlow`; composables are stateless
  apart from purely visual state (dialogs, scroll).
* **One-off events** (order placed → navigate) use a `Channel` exposed as a `Flow`.
* **Shared state** (cart badge, favourites, unread count, quick-add) lives in the activity-scoped
  `ShopViewModel`, provided through `LocalShop` / `LocalFoodActions`.
* **Pricing** is computed in exactly one place, `PriceCalculator`, and used by cart, checkout,
  order creation and the seeder — so every total in the app is consistent.

## Persistence

| Store | Contents |
|---|---|
| Room `samplefood_demo.db` | cart items, orders (items + status history as JSON), favourites, addresses, notifications |
| DataStore `samplefood_demo_prefs` | onboarding done, applied coupon, restaurant open/closed, seeded flag |
| In-memory | pending checkout while on the demo payment screen |

The menu itself is static `MockData`; `MenuRepositoryImpl` adds a short simulated load so loading
skeletons can be shown.

## Order simulation

`OrderRepositoryImpl.placeOrder` stores the order and launches a coroutine in the app scope that
advances the status every 20 s along the type-specific steps
(`Delivery: Placed → Accepted → Preparing → Picked up by rider → Out for delivery → Delivered`,
`Pickup: Placed → Accepted → Preparing → Ready for pickup → Picked up`). Each change appends to the
order's history and creates a local notification. Simulations resume after process restart.
A `Mutex` serialises manual (“Simulate next status”) and automatic updates.

## Navigation

String routes in `Routes.kt`, one `NavHost` in `AppRoot.kt`. Five top-level tabs (Home, Menu,
My Orders, Favourites, Profile) share a bottom bar; a floating **View Cart** bar appears on browse
screens whenever the cart is not empty. Order placement pops back to Home so Back from the
confirmation screen never returns to checkout.

## Moving from demo to production

1. Replace `MenuRepositoryImpl` / `OrderRepositoryImpl` with API-backed implementations of the same
   interfaces (e.g. Retrofit) — screens and ViewModels do not change.
2. Swap `PaymentViewModel` for a real gateway SDK integration.
3. Replace the order simulator with server push (FCM) status updates.
4. Add authentication behind `SessionRepository`.

## Tests

`app/src/test` — JVM unit tests for the domain layer: unit prices with variants/add-ons, GST, delivery
fee thresholds, every coupon rule, search/filter/sort, checkout and address validation, order status
flows, and integrity of the mock data (≥25 dishes, unique IDs and images).
