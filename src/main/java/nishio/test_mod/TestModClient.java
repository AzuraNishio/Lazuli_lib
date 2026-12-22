package nishio.test_mod;
/** Client entry point for the test mod. */

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import nishio.lazuli_lib.core.tools.LazuliShaderDevTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TestModClient implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("Really Cool Mod");
	public static final String MOD_ID = "test_mod";



	@Override
	public void onInitializeClient() {
		LOGGER.info("Really cool mod loading");
		TestRenderer.register();
        TestModShaders.registerShaders();

		LazuliShaderDevTools.enableFastShaderReloading();
    }

	public static Identifier id(String id){
		return Identifier.fromNamespaceAndPath(MOD_ID, id);
	}
}