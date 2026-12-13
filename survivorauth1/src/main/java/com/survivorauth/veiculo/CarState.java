package com.survivorauth.veiculo;

import de.maxhenkel.car.entity.car.base.EntityGenericCar;
import net.minecraft.nbt.CompoundTag;

/**
 * O que o UCM não tem e nós guardamos no próprio carro (persistent data, salvo com a entidade):
 * vela, bateria removível, radiador com água, tanque com integridade.
 * O motor continua sendo o "dano" do próprio UCM (0 = novo, 100 = morto).
 */
final class CarState {
    static final String KEY = "zs_carro";

    boolean sparkPlug;
    boolean battery;
    boolean radiator;
    int radiatorHealth; // 0-100
    int water;          // 0-100
    int tankHealth;     // 0-100
    float lastDamage;   // dano do UCM no último tick, para perceber batidas
    boolean wreck;      // nasceu pelo spawn de carros abandonados

    /** Carro sem dados (montado na oficina, /summon, mundo antigo): começa completo. */
    static CarState of(EntityGenericCar car) {
        CompoundTag root = car.getPersistentData();
        CarState s = new CarState();
        if (!root.contains(KEY)) {
            s.sparkPlug = true;
            s.battery = true;
            s.radiator = true;
            s.radiatorHealth = 100;
            s.water = 100;
            s.tankHealth = 100;
            s.lastDamage = car.getDamage();
            s.save(car);
            return s;
        }
        CompoundTag t = root.getCompound(KEY);
        s.sparkPlug = t.getBoolean("vela");
        s.battery = t.getBoolean("bateria");
        s.radiator = t.getBoolean("radiador");
        s.radiatorHealth = t.getInt("radiadorHp");
        s.water = t.getInt("agua");
        s.tankHealth = t.getInt("tanqueHp");
        s.lastDamage = t.getFloat("ultimoDano");
        s.wreck = t.getBoolean("abandonado");
        return s;
    }

    void save(EntityGenericCar car) {
        CompoundTag t = new CompoundTag();
        t.putBoolean("vela", sparkPlug);
        t.putBoolean("bateria", battery);
        t.putBoolean("radiador", radiator);
        t.putInt("radiadorHp", clamp(radiatorHealth));
        t.putInt("agua", clamp(water));
        t.putInt("tanqueHp", clamp(tankHealth));
        t.putFloat("ultimoDano", lastDamage);
        t.putBoolean("abandonado", wreck);
        car.getPersistentData().put(KEY, t);
    }

    /** Radiador que de fato refrigera: instalado, inteiro e com água. */
    boolean cooling() {
        return radiator && radiatorHealth > 0 && water > 0;
    }

    static int clamp(int v) {
        return Math.max(0, Math.min(100, v));
    }
}
