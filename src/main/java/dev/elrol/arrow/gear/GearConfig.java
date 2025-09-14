package dev.elrol.arrow.gear;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mongodb.lang.NonNull;
import dev.elrol.arrow.config._BaseConfig;

import java.util.HashMap;
import java.util.Map;

public class GearConfig extends _BaseConfig {

    public static Codec<GearConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            StatsConfig.CODEC.fieldOf("stats").forGetter(data -> data.stats),
            Codec.INT.fieldOf("skillBarDelay").forGetter(data -> data.skillBarDelay),
            Codec.BOOL.fieldOf("enableSkillCap").forGetter(data -> data.enableSkillCap),
            Codec.INT.fieldOf("skillLevelCap").forGetter(data -> data.skillLevelCap),
            Codec.FLOAT.fieldOf("xpPerLevel").forGetter(data -> data.xpPerLevel),
            Codec.FLOAT.fieldOf("gapBetweenLevel").forGetter(data -> data.gapBetweenLevel)
    ).apply(instance, (stats, skillBarDelay, enableSkillCap, skillLevelCap, xpPerLevel, gapBetweenLevel) -> {
        GearConfig data = new GearConfig();
        data.stats = stats;
        data.skillBarDelay = skillBarDelay;
        data.enableSkillCap = enableSkillCap;
        data.skillLevelCap = skillLevelCap;
        data.xpPerLevel = xpPerLevel;
        data.gapBetweenLevel = gapBetweenLevel;
        return data;
    }));

    public StatsConfig stats = new StatsConfig();
    public int skillBarDelay = 10;
    public boolean enableSkillCap = true;
    public int skillLevelCap = 100;

    //https://blog.jakelee.co.uk/converting-levels-into-xp-vice-versa
    //xpPerLevel: affecting the amount of XP (lower values = more XP required per level)
    public float xpPerLevel = 0.07f;
    //gapBetweenLevel: being how quickly the required xp per level should increase (higher values = larger gaps between levels)
    public float gapBetweenLevel = 2.0f;

    public GearConfig() {
        super("mmo");

        validateStatConfig("mining");
        validateStatConfig("excavating");
        validateStatConfig("brewing");
    }

    private void validateStatConfig(String ID) {
        stats.get(ID);
    }

    public StatConfig get(String ID) {
        if(stats.statConfigs.containsKey(ID)) return stats.statConfigs.get(ID);
        StatConfig statConfig = new StatConfig();
        stats.statConfigs.put(ID, statConfig);
        save();
        return statConfig;
    }

    public String getXpFormula(String ID) {
        StatConfig data = get(ID);
        if(data == null) return "";
        return data.xpFormula;
    }

    public Map<String, Integer> getValueMap(String ID) {
        StatConfig data = get(ID);
        return data == null ? new HashMap<>() : data.valueMap;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends _BaseConfig> Codec<T> getCodec() {
        return (Codec<T>) CODEC;
    }

    public static class StatsConfig {
        public static final Codec<StatsConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.unboundedMap(Codec.STRING, StatConfig.CODEC).fieldOf("statConfigs").forGetter(data -> data.statConfigs)
        ).apply(instance, (statConfigs) -> {
            StatsConfig data = new StatsConfig();
            data.statConfigs.putAll(statConfigs);
            return data;
        }));

        public Map<String, StatConfig> statConfigs = new HashMap<>();

        @NonNull
        public StatConfig get(String ID) {
            if(statConfigs.containsKey(ID)) return statConfigs.get(ID);
            StatConfig statConfig = new StatConfig();
            statConfigs.put(ID, statConfig);
            return statConfig;
        }


    }

    public static class StatConfig {
        public static final Codec<StatConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.fieldOf("xpFormula").forGetter(data -> data.xpFormula),
                Codec.unboundedMap(Codec.STRING, Codec.INT).fieldOf("valueMap").forGetter(data -> data.valueMap)
        ).apply(instance, (xpFormula, valueMap) -> {
            StatConfig data = new StatConfig();
            data.xpFormula = xpFormula;
            data.valueMap.putAll(valueMap);
            return data;
        }));

        // L = Current Skill Level
        // X = Xp Per Level
        // Y = Gap Between Levels
        String xpFormula = "( L / X ) ^ Y";
        Map<String, Integer> valueMap = new HashMap<>();

        public boolean hasKey(String ID) {
            return valueMap.containsKey(ID);
        }

        public int getValue(String ID) {
            return valueMap.getOrDefault(ID, -1);
        }
    }
}
