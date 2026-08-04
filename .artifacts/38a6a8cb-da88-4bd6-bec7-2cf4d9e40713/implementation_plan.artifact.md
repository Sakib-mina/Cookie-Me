# Unified History (Recipes & Gifts) Implementation Plan

The user wants to track "Gift History" alongside "Recipe History" in the `HistoryFragment`. The design will be updated to a premium, user-friendly style by removing redundant coin info and adding a segmented way to switch between the two logs.

## User Review Required

> [!IMPORTANT]
> - I will add a `GIFT_HISTORY` collection in Firestore.
> - Every time a user gifts coins, a record will be saved identifying the sender, recipient, amount, and timestamp.
> - The `HistoryFragment` will now feature a "Recipes" and "Gifts" selection to switch views.
> - The top profile/coins/top-up section in `HistoryFragment` will be removed as requested.

## Proposed Changes

### [Component] Data & Models

#### [NEW] [GiftHistoryModel.kt](file:///C:/Users/User/CreativeIT/CookieMe2/app/src/main/java/com/shajin/cookieme/data/model/GiftHistoryModel.kt)
- Define `GiftHistoryModel` with fields: `id`, `senderUid`, `senderEmail`, `recipientUid`, `recipientEmail`, `amount`, `timestamp`.

#### [MODIFY] [Nodes.kt](file:///C:/Users/User/CreativeIT/CookieMe2/app/src/main/java/com/shajin/cookieme/core/utils/Nodes.kt)
- Add `const val GIFT_HISTORY = "GiftHistory"`.

### [Component] Repository & ViewModel

#### [MODIFY] [AuthRepository.kt](file:///C:/Users/User/CreativeIT/CookieMe2/app/src/main/java/com/shajin/cookieme/data/repository/AuthRepository.kt)
- Update `giftCoins` to log the transaction into the `GIFT_HISTORY` collection.
- Add `getGiftHistory(userId: String): Flow<Resource<List<GiftHistoryModel>>>`.

#### [MODIFY] [AuthViewModel.kt](file:///C:/Users/User/CreativeIT/CookieMe2/app/src/main/java/com/shajin/cookieme/view/viewModel/AuthViewModel.kt)
- Add `giftHistory` StateFlow.
- Add `fetchGiftHistory()` function.

### [Component] UI / UX

#### [MODIFY] [fragment_history.xml](file:///C:/Users/User/CreativeIT/CookieMe2/app/src/main/res/layout/fragment_history.xml)
- Remove the top `RelativeLayout` (profile, coins, top-up).
- Add a stylized `TabLayout` or segmented buttons for "Recipes" and "Gifts".
- Refine the "Kitchen Log" title section.

#### [NEW] [item_gift_history.xml](file:///C:/Users/User/CreativeIT/CookieMe2/app/src/main/res/layout/item_gift_history.xml)
- Design a premium card showing:
    - Gift icon (or arrow indicating Sent/Received).
    - Other user's email.
    - Coin amount (with `+` or `-` prefix).
    - Relative timestamp.

#### [MODIFY] [HistoryAdapter.kt](file:///C:/Users/User/CreativeIT/CookieMe2/app/src/main/java/com/shajin/cookieme/view/adapter/HistoryAdapter.kt)
- Update to support two item types: `RecipeModel` and `GiftHistoryModel`.

#### [MODIFY] [HistoryFragment.kt](file:///C:/Users/User/CreativeIT/CookieMe2/app/src/main/java/com/shajin/cookieme/view/ui/dashboard/HistoryFragment.kt)
- Handle tab switching.
- Collect both `unlockedRecipes` and `giftHistory` and update the adapter accordingly.

## Verification Plan

### Automated Tests
- `gradlew assembleDebug` to verify no resource or compilation errors.

### Manual Verification
- Go to "Gift" tab, gift coins to a user.
- Go to "History" tab, switch to "Gifts" and verify the record exists.
- Unlock a recipe and verify it appears in the "Recipes" section of history.
- Verify the top profile section is gone from history.
