package com.github.itsdukey.banktoggles;

import com.google.inject.Provides;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.events.ClientTick;
import net.runelite.api.widgets.Widget;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.events.ConfigChanged;

@Slf4j
@PluginDescriptor(
        name = "Bank Toggles",
        description = "Provides various toggles for the bank interface.",
        tags = {"bank", "placeholder", "hide", "ui", "layout", "search"}
)
public class BankTogglesPlugin extends Plugin
{
    @Inject
    private Client client;

    @Inject
    private BankTogglesConfig config;

    @Provides
    BankTogglesConfig provideConfig(ConfigManager configManager)
    {
        return configManager.getConfig(BankTogglesConfig.class);
    }

    private static final int BANK_GROUP_ID = 12;

    private static final int SWAP_INSERT = 17;
    private static final int SWAP_INSERT_GRAPHIC = 18;
    private static final int NOTE = 19;
    private static final int NOTE_GRAPHIC = 20;

    // Individual Quantity Selectors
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

    // Search Button
    private static final int SEARCH = 36;
    private static final int SEARCH_GRAPHIC = 37;

    private static final int DEPOSIT_CONTAINERS = 39;
    private static final int DEPOSIT_CONTAINERS_GRAPHIC = 40;
    private static final int DEPOSIT_INV = 41;
    private static final int DEPOSIT_INV_GRAPHIC = 42;
    private static final int DEPOSIT_WORN = 43;
    private static final int DEPOSIT_WORN_GRAPHIC = 44;

    @Override
    protected void startUp() throws Exception
    {
        log.info("Bank Toggles Plugin started!");
    }

    @Override
    protected void shutDown() throws Exception
    {
        log.info("Bank Toggles Plugin stopped!");
        restoreAllWidgets();
    }

    @Subscribe
    public void onClientTick(ClientTick event)
    {
        Widget bankContainer = client.getWidget(BANK_GROUP_ID, PLACEHOLDER);
        if (bankContainer == null) return;

        setWidgetHidden(SWAP_INSERT, SWAP_INSERT_GRAPHIC, config.hideSwapInsert());
        setWidgetHidden(NOTE, NOTE_GRAPHIC, config.hideNote());

        setWidgetHidden(QUANTITY_1, QUANTITY_1_TEXT, config.hideQuantity1());
        setWidgetHidden(QUANTITY_5, QUANTITY_5_TEXT, config.hideQuantity5());
        setWidgetHidden(QUANTITY_10, QUANTITY_10_TEXT, config.hideQuantity10());
        setWidgetHidden(QUANTITY_X, QUANTITY_X_TEXT, config.hideQuantityX());
        setWidgetHidden(QUANTITY_ALL, QUANTITY_ALL_TEXT, config.hideQuantityAll());

        setWidgetHidden(PLACEHOLDER, PLACEHOLDER_GRAPHIC, config.hidePlaceholder());

        // Apply search toggle
        setWidgetHidden(SEARCH, SEARCH_GRAPHIC, config.hideSearch());

        setWidgetHidden(DEPOSIT_CONTAINERS, DEPOSIT_CONTAINERS_GRAPHIC, config.hideDepositContainers());
        setWidgetHidden(DEPOSIT_INV, DEPOSIT_INV_GRAPHIC, config.hideDepositInventory());
        setWidgetHidden(DEPOSIT_WORN, DEPOSIT_WORN_GRAPHIC, config.hideDepositWorn());
    }

    @Subscribe
    public void onConfigChanged(ConfigChanged event)
    {
        if (!event.getGroup().equals("banktoggles")) return;
        restoreAllWidgets();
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

        // Restore search button
        setWidgetHidden(SEARCH, SEARCH_GRAPHIC, false);

        setWidgetHidden(DEPOSIT_CONTAINERS, DEPOSIT_CONTAINERS_GRAPHIC, false);
        setWidgetHidden(DEPOSIT_INV, DEPOSIT_INV_GRAPHIC, false);
        setWidgetHidden(DEPOSIT_WORN, DEPOSIT_WORN_GRAPHIC, false);
    }
}