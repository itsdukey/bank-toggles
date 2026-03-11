package com.github.itsdukey.banktoggles;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class BankTogglesPluginTest
{
    public static void main(String[] args) throws Exception
    {
        ExternalPluginManager.loadBuiltin(BankTogglesPlugin.class);
        RuneLite.main(args);
    }
}