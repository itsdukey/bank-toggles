package com.github.itsdukey.banktoggles;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("banktoggles")
public interface BankTogglesConfig extends Config
{
    @ConfigItem(
            keyName = "hidePlaceholder",
            name = "Hide Placeholder",
            description = "Hides the placeholder button",
            position = 1
    )
    default boolean hidePlaceholder() { return false; }

    @ConfigItem(
            keyName = "hideSwapInsert",
            name = "Hide Swap/Insert",
            description = "Hides the swap/insert button",
            position = 2
    )
    default boolean hideSwapInsert() { return false; }

    @ConfigItem(
            keyName = "hideNote",
            name = "Hide Note",
            description = "Hides the note button",
            position = 3
    )
    default boolean hideNote() { return false; }

    @ConfigItem(
            keyName = "hideQuantity1",
            name = "Hide Quantity 1",
            description = "Hides the 1 quantity button",
            position = 4
    )
    default boolean hideQuantity1() { return false; }

    @ConfigItem(
            keyName = "hideQuantity5",
            name = "Hide Quantity 5",
            description = "Hides the 5 quantity button",
            position = 5
    )
    default boolean hideQuantity5() { return false; }

    @ConfigItem(
            keyName = "hideQuantity10",
            name = "Hide Quantity 10",
            description = "Hides the 10 quantity button",
            position = 6
    )
    default boolean hideQuantity10() { return false; }

    @ConfigItem(
            keyName = "hideQuantityX",
            name = "Hide Quantity X",
            description = "Hides the X quantity button",
            position = 7
    )
    default boolean hideQuantityX() { return false; }

    @ConfigItem(
            keyName = "hideQuantityAll",
            name = "Hide Quantity All",
            description = "Hides the All quantity button",
            position = 8
    )
    default boolean hideQuantityAll() { return false; }

    @ConfigItem(
            keyName = "hideDepositContainers",
            name = "Hide Deposit Containers",
            description = "Hides the deposit looting bag/containers button",
            position = 9
    )
    default boolean hideDepositContainers() { return false; }

    @ConfigItem(
            keyName = "hideDepositInventory",
            name = "Hide Deposit Inventory",
            description = "Hides the deposit inventory button",
            position = 10
    )
    default boolean hideDepositInventory() { return false; }

    @ConfigItem(
            keyName = "hideDepositWorn",
            name = "Hide Deposit Worn",
            description = "Hides the deposit worn equipment button",
            position = 11
    )
    default boolean hideDepositWorn() { return false; }

    @ConfigItem(
            keyName = "hideSearch",
            name = "Hide Search",
            description = "Hides the search button",
            position = 12
    )
    default boolean hideSearch() { return false; }

    @ConfigItem(
            keyName = "showResetButton",
            name = "Show Reset Button In Bank",
            description = "Shows the custom Reset Toggles icon button in the bank",
            position = 13
    )
    default boolean showResetButton() { return false; } // false means it is hidden by default!
}