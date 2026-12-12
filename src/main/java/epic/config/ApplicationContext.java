package epic.config;

import epic.equipment.EquipmentInstaller;

import org.glassfish.jersey.server.ResourceConfig;

public class ApplicationContext {

    public static ResourceConfig createResourceConfig() {
        ResourceConfig resourceConfig = new ResourceConfig();

        EquipmentInstaller equipmentInstaller =
                new EquipmentInstaller();

        equipmentInstaller.install(resourceConfig);

        return resourceConfig;
    }
}
