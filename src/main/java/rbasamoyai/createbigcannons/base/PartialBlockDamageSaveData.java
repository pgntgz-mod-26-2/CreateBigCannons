package rbasamoyai.createbigcannons.base;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import it.unimi.dsi.fastutil.objects.Object2FloatLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import rbasamoyai.createbigcannons.CreateBigCannons;

public class PartialBlockDamageSaveData extends SavedData {

	private static final int MAX_DAMAGES_PER_DIMENSION = 32768;

	private record DamageEntry(BlockPos pos, float damage) {
		static final Codec<DamageEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			BlockPos.CODEC.fieldOf("Pos").forGetter(DamageEntry::pos),
			Codec.FLOAT.fieldOf("Damage").forGetter(DamageEntry::damage)
		).apply(instance, DamageEntry::new));
	}

	private static final Codec<PartialBlockDamageSaveData> CODEC = Codec.unboundedMap(
		ResourceKey.codec(Registries.DIMENSION),
		DamageEntry.CODEC.listOf()
	).fieldOf("BlockDamage").codec().xmap(PartialBlockDamageSaveData::fromMap, PartialBlockDamageSaveData::toMap);

	private static final SavedDataType<PartialBlockDamageSaveData> TYPE = new SavedDataType<>(
		CreateBigCannons.resource("createbigcannons_block_damage"),
		PartialBlockDamageSaveData::new,
		CODEC
	);

	private final Object2ObjectLinkedOpenHashMap<ResourceKey<Level>, Object2FloatLinkedOpenHashMap<BlockPos>> blockDamage = new Object2ObjectLinkedOpenHashMap<>();

	private PartialBlockDamageSaveData() {
	}

	public Map<ResourceKey<Level>, Object2FloatLinkedOpenHashMap<BlockPos>> getBlockDamage() {
		return this.blockDamage;
	}

	private Map<ResourceKey<Level>, List<DamageEntry>> toMap() {
		Object2ObjectLinkedOpenHashMap<ResourceKey<Level>, List<DamageEntry>> out = new Object2ObjectLinkedOpenHashMap<>();
		for (Map.Entry<ResourceKey<Level>, Object2FloatLinkedOpenHashMap<BlockPos>> entry : this.blockDamage.object2ObjectEntrySet()) {
			List<DamageEntry> list = new ArrayList<>(entry.getValue().size());
			for (var e : entry.getValue().object2FloatEntrySet()) {
				list.add(new DamageEntry(e.getKey(), e.getFloatValue()));
			}
			out.put(entry.getKey(), list);
		}
		return out;
	}

	private static PartialBlockDamageSaveData fromMap(Map<ResourceKey<Level>, List<DamageEntry>> map) {
		PartialBlockDamageSaveData savedata = new PartialBlockDamageSaveData();
		for (Map.Entry<ResourceKey<Level>, List<DamageEntry>> entry : map.entrySet()) {
			List<DamageEntry> list = entry.getValue();
			int len = Math.min(list.size(), MAX_DAMAGES_PER_DIMENSION);
			Object2FloatLinkedOpenHashMap<BlockPos> damages = new Object2FloatLinkedOpenHashMap<>(len);
			for (int i = 0; i < len; ++i) {
				DamageEntry de = list.get(i);
				damages.put(de.pos(), de.damage());
			}
			savedata.blockDamage.put(entry.getKey(), damages);
		}
		return savedata;
	}

	public static PartialBlockDamageSaveData load(MinecraftServer server) {
		return server.overworld()
			.getDataStorage()
			.computeIfAbsent(TYPE);
	}

}
