package com.github.itsdukey.banktoggles;

import com.google.inject.Provides;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.ScriptID;
import net.runelite.api.events.ClientTick;
import net.runelite.api.events.MenuOpened;
import net.runelite.api.events.ScriptPostFired;
import net.runelite.api.widgets.JavaScriptCallback;
import net.runelite.api.widgets.Widget;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.game.SpriteManager;
import net.runelite.client.game.SpriteOverride;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.events.ConfigChanged;

@Slf4j
@PluginDescriptor(
        name = "Bank Toggles",
        description = "Provides various toggles for the bank interface. Right click Bottom Buttons in bank to hide",
        tags = {"bank", "placeholder", "hide", "ui", "layout", "search"}
)
public class BankTogglesPlugin extends Plugin
{
    @Inject
    private Client client;

    @Inject
    private BankTogglesConfig config;

    @Inject
    private ConfigManager configManager;

    @Inject
    private SpriteManager spriteManager;

    @Provides
    BankTogglesConfig provideConfig(ConfigManager configManager)
    {
        return configManager.getConfig(BankTogglesConfig.class);
    }

    private static final String CONFIG_GROUP = "banktoggles";
    private static final int BANK_GROUP_ID = 12;

    private static final int SWAP_INSERT = 17;
    private static final int SWAP_INSERT_GRAPHIC = 18;
    private static final int NOTE = 19;
    private static final int NOTE_GRAPHIC = 20;
    private static final int QUANTITY_1 = 23;
    private static final int QUANTITY_1_TEXT = 24;
    private static final int QUANTITY_5 = 25;
    private static final int QUANTITY_5_TEXT = 26;
    private static final int QUANTITY_10 = 27;
    private static final int QUANTITY_10_TEXT = 28;
    private static final int QUANTITY_X = 29;
    private static final int QUANTITY_X_TEXT = 30;
    private static final int QUANTITY_ALL = 31;
    private static final int QUANTITY_ALL_TEXT = 32;
    private static final int PLACEHOLDER = 34;
    private static final int PLACEHOLDER_GRAPHIC = 35;
    private static final int SEARCH = 36;
    private static final int SEARCH_GRAPHIC = 37;
    private static final int DEPOSIT_CONTAINERS = 39;
    private static final int DEPOSIT_CONTAINERS_GRAPHIC = 40;
    private static final int DEPOSIT_INV = 41;
    private static final int DEPOSIT_INV_GRAPHIC = 42;
    private static final int DEPOSIT_WORN = 43;
    private static final int DEPOSIT_WORN_GRAPHIC = 44;

    // Cache the button so we don't have to search for it constantly
    private Widget customResetButton;

    public enum ResetButtonSprite implements SpriteOverride
    {
        NORMAL("/reset.png", -20000),
        HOVER("/reset_hover.png", -20001);

        private final String fileName;
        private final int spriteId;

        ResetButtonSprite(String fileName, int spriteId)
        {
            this.fileName = fileName;
            this.spriteId = spriteId;
        }

        @Override
        public int getSpriteId() { return spriteId; }

        @Override
        public String getFileName() { return fileName; }
    }

    @Override
    protected void startUp() throws Exception
    {
        log.info("Bank Toggles Plugin started!");
        spriteManager.addSpriteOverrides(ResetButtonSprite.values());
    }

    @Override
    protected void shutDown() throws Exception
    {
        log.info("Bank Toggles Plugin stopped!");
        restoreAllWidgets();
        spriteManager.removeSpriteOverrides(ResetButtonSprite.values());
        customResetButton = null;
    }

    @Subscribe
    public void onScriptPostFired(ScriptPostFired event)
    {
        if (event.getScriptId() == ScriptID.BANKMAIN_BUILD)
        {
            Widget rootWidget = client.getWidget(BANK_GROUP_ID, 1);
            if (rootWidget == null) return;

            Widget[] children = rootWidget.getChildren();
            if (children != null)
            {
                for (Widget w : children)
                {
                    if (w != null && "Toggles".equals(w.getName()))
                    {
                        // The button already exists, just update our cache and visibility
                        customResetButton = w;
                        customResetButton.setHidden(!config.showResetButton());
                        return;
                    }
                }
            }

            // Create the button and save it to our cached variable
            customResetButton = rootWidget.createChild(-1, 5);

            customResetButton.setSpriteId(ResetButtonSprite.NORMAL.getSpriteId());
            customResetButton.setXPositionMode(2);
            customResetButton.setYPositionMode(2);

            customResetButton.setOriginalX(34);
            customResetButton.setOriginalY(44);

            customResetButton.setOriginalWidth(18);
            customResetButton.setOriginalHeight(17);

            customResetButton.setHasListener(true);
            customResetButton.setAction(0, "Reset");
            customResetButton.setName("Toggles");

            customResetButton.setOnMouseOverListener((JavaScriptCallback) e -> customResetButton.setSpriteId(ResetButtonSprite.HOVER.getSpriteId()));
            customResetButton.setOnMouseLeaveListener((JavaScriptCallback) e -> customResetButton.setSpriteId(ResetButtonSprite.NORMAL.getSpriteId()));

            customResetButton.setOnOpListener((JavaScriptCallback) e -> resetAllToggles());

            customResetButton.setHidden(!config.showResetButton());
            customResetButton.revalidate();
        }
    }

    @Subscribe
    public void onClientTick(ClientTick event)
    {
        Widget bankContainer = client.getWidget(BANK_GROUP_ID, PLACEHOLDER);
        if (bankContainer == null)
        {
            customResetButton = null; // Clear cache when bank closes
            return;
        }

        // Extremely fast, zero-search visibility update!
        if (customResetButton != null)
        {
            customResetButton.setHidden(!config.showResetButton());
        }

        setWidgetHidden(SWAP_INSERT, SWAP_INSERT_GRAPHIC, config.hideSwapInsert());
        setWidgetHidden(NOTE, NOTE_GRAPHIC, config.hideNote());
        setWidgetHidden(QUANTITY_1, QUANTITY_1_TEXT, config.hideQuantity1());
        setWidgetHidden(QUANTITY_5, QUANTITY_5_TEXT, config.hideQuantity5());
        setWidgetHidden(QUANTITY_10, QUANTITY_10_TEXT, config.hideQuantity10());
        setWidgetHidden(QUANTITY_X, QUANTITY_X_TEXT, config.hideQuantityX());
        setWidgetHidden(QUANTITY_ALL, QUANTITY_ALL_TEXT, config.hideQuantityAll());
        setWidgetHidden(PLACEHOLDER, PLACEHOLDER_GRAPHIC, config.hidePlaceholder());
        setWidgetHidden(SEARCH, SEARCH_GRAPHIC, config.hideSearch());
        setWidgetHidden(DEPOSIT_CONTAINERS, DEPOSIT_CONTAINERS_GRAPHIC, config.hideDepositContainers());
        setWidgetHidden(DEPOSIT_INV, DEPOSIT_INV_GRAPHIC, config.hideDepositInventory());
        setWidgetHidden(DEPOSIT_WORN, DEPOSIT_WORN_GRAPHIC, config.hideDepositWorn());
    }

    @Subscribe
    public void onConfigChanged(ConfigChanged event)
    {
        if (!event.getGroup().equals(CONFIG_GROUP)) return;
        restoreAllWidgets();
    }

    @Subscribe
    public void onMenuOpened(MenuOpened event)
    {
        Widget bankContainer = client.getWidget(BANK_GROUP_ID, PLACEHOLDER);
        if (bankContainer == null) return;

        MenuEntry[] entries = event.getMenuEntries();
        for (MenuEntry entry : entries)
        {
            Widget w = entry.getWidget();
            if (w == null) continue;

            int childId = w.getId() & 0xFFFF;

            String toggleName = getToggleNameFromWidget(childId);
            if (toggleName != null)
            {
                client.createMenuEntry(-1)
                        .setOption("Hide " + toggleName)
                        .setTarget(entry.getTarget())
                        .setType(MenuAction.RUNELITE)
                        .onClick(e -> toggleConfig(toggleName));
            }
        }
    }

    private String getToggleNameFromWidget(int childId)
    {
        switch (childId)
        {
            case SWAP_INSERT: return "Swap/Insert";
            case NOTE: return "Note";
            case QUANTITY_1: return "Quantity 1";
            case QUANTITY_5: return "Quantity 5";
            case QUANTITY_10: return "Quantity 10";
            case QUANTITY_X: return "Quantity X";
            case QUANTITY_ALL: return "Quantity All";
            case PLACEHOLDER: return "Placeholder";
            case SEARCH: return "Search";
            case DEPOSIT_CONTAINERS: return "Deposit Containers";
            case DEPOSIT_INV: return "Deposit Inventory";
            case DEPOSIT_WORN: return "Deposit Worn";
            default: return null;
        }
    }

    private void toggleConfig(String name)
    {
        switch (name)
        {
            case "Swap/Insert": configManager.setConfiguration(CONFIG_GROUP, "hideSwapInsert", !config.hideSwapInsert()); break;
            case "Note": configManager.setConfiguration(CONFIG_GROUP, "hideNote", !config.hideNote()); break;
            case "Quantity 1": configManager.setConfiguration(CONFIG_GROUP, "hideQuantity1", !config.hideQuantity1()); break;
            case "Quantity 5": configManager.setConfiguration(CONFIG_GROUP, "hideQuantity5", !config.hideQuantity5()); break;
            case "Quantity 10": configManager.setConfiguration(CONFIG_GROUP, "hideQuantity10", !config.hideQuantity10()); break;
            case "Quantity X": configManager.setConfiguration(CONFIG_GROUP, "hideQuantityX", !config.hideQuantityX()); break;
            case "Quantity All": configManager.setConfiguration(CONFIG_GROUP, "hideQuantityAll", !config.hideQuantityAll()); break;
            case "Placeholder": configManager.setConfiguration(CONFIG_GROUP, "hidePlaceholder", !config.hidePlaceholder()); break;
            case "Search": configManager.setConfiguration(CONFIG_GROUP, "hideSearch", !config.hideSearch()); break;
            case "Deposit Containers": configManager.setConfiguration(CONFIG_GROUP, "hideDepositContainers", !config.hideDepositContainers()); break;
            case "Deposit Inventory": configManager.setConfiguration(CONFIG_GROUP, "hideDepositInventory", !config.hideDepositInventory()); break;
            case "Deposit Worn": configManager.setConfiguration(CONFIG_GROUP, "hideDepositWorn", !config.hideDepositWorn()); break;
        }
    }

    private void resetAllToggles()
    {
        configManager.setConfiguration(CONFIG_GROUP, "hideSwapInsert", false);
        configManager.setConfiguration(CONFIG_GROUP, "hideNote", false);
        configManager.setConfiguration(CONFIG_GROUP, "hideQuantity1", false);
        configManager.setConfiguration(CONFIG_GROUP, "hideQuantity5", false);
        configManager.setConfiguration(CONFIG_GROUP, "hideQuantity10", false);
        configManager.setConfiguration(CONFIG_GROUP, "hideQuantityX", false);
        configManager.setConfiguration(CONFIG_GROUP, "hideQuantityAll", false);
        configManager.setConfiguration(CONFIG_GROUP, "hidePlaceholder", false);
        configManager.setConfiguration(CONFIG_GROUP, "hideSearch", false);
        configManager.setConfiguration(CONFIG_GROUP, "hideDepositContainers", false);
        configManager.setConfiguration(CONFIG_GROUP, "hideDepositInventory", false);
        configManager.setConfiguration(CONFIG_GROUP, "hideDepositWorn", false);
    }

    private void setWidgetHidden(int buttonId, int graphicId, boolean hidden)
    {
        Widget button = client.getWidget(BANK_GROUP_ID, buttonId);
        Widget graphic = client.getWidget(BANK_GROUP_ID, graphicId);

        if (button != null) button.setHidden(hidden);
        if (graphic != null) graphic.setHidden(hidden);
    }

    private void restoreAllWidgets()
    {
        setWidgetHidden(SWAP_INSERT, SWAP_INSERT_GRAPHIC, false);
        setWidgetHidden(NOTE, NOTE_GRAPHIC, false);
        setWidgetHidden(QUANTITY_1, QUANTITY_1_TEXT, false);
        setWidgetHidden(QUANTITY_5, QUANTITY_5_TEXT, false);
        setWidgetHidden(QUANTITY_10, QUANTITY_10_TEXT, false);
        setWidgetHidden(QUANTITY_X, QUANTITY_X_TEXT, false);
        setWidgetHidden(QUANTITY_ALL, QUANTITY_ALL_TEXT, false);
        setWidgetHidden(PLACEHOLDER, PLACEHOLDER_GRAPHIC, false);
        setWidgetHidden(SEARCH, SEARCH_GRAPHIC, false);
        setWidgetHidden(DEPOSIT_CONTAINERS, DEPOSIT_CONTAINERS_GRAPHIC, false);
        setWidgetHidden(DEPOSIT_INV, DEPOSIT_INV_GRAPHIC, false);
        setWidgetHidden(DEPOSIT_WORN, DEPOSIT_WORN_GRAPHIC, false);
    }
}