package com.bse.client;

import net.fabricmc.api.ClientModInitializer;

public class AdvancedSurvivalClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		GunTracers.initialize();
	}
}