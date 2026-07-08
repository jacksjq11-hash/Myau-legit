package myau.fabric;

import net.fabricmc.api.ClientModInitializer;

/**
 * Fabric 客户端入口点
 * 用于在 Lunar Client (Genesis/Fabric) 环境下加载
 */
public class FabricClientInit implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        System.out.println("========================================");
        System.out.println("    Myau Client - Fabric Entry");
        System.out.println("    Loading in Lunar Client / Fabric");
        System.out.println("========================================");

        // 初始化客户端
        try {
            myau.init.Initializer initializer = new myau.init.Initializer();
            System.out.println("[Myau Fabric] Client initialized successfully!");
        } catch (Exception e) {
            System.err.println("[Myau Fabric] Initialization failed:");
            e.printStackTrace();
        }
    }
}
