package com.github.glodblock.eae.proxy;

import com.github.glodblock.eae.client.render.EAEPlaneModelLoader;
import com.github.glodblock.eae.register.ClientRegister;
import com.github.glodblock.eae.register.ServerRegister;
import net.minecraftforge.client.model.ModelLoaderRegistry;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

public class ClientProxy extends CommonProxy {

    @Override
    public ServerRegister createRegistryHandler() {
        return new ClientRegister();
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        ModelLoaderRegistry.registerLoader(new EAEPlaneModelLoader());
    }

}
