package ru.galacticube.worldgen.structure.dungeon;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.structure.StructurePieceType;
import ru.galacticube.GalacticubeMod;

public final class GCStructurePieces {
	private GCStructurePieces() {}

	public static StructurePieceType MERCURY_CRYPT_PIECE;
	public static StructurePieceType IO_FORGE_PIECE;
	public static StructurePieceType EUROPA_TEMPLE_PIECE;
	public static StructurePieceType GANYMEDE_FORT_PIECE;
	public static StructurePieceType CALLISTO_TOMB_PIECE;
	public static StructurePieceType ENCELADUS_LAB_PIECE;
	public static StructurePieceType TITAN_CITADEL_PIECE;
	// Wave 2
	public static StructurePieceType MIRANDA_ABYSS_PIECE;
	public static StructurePieceType ARIEL_BASTION_PIECE;
	public static StructurePieceType TRITON_CRYPT_PIECE;
	public static StructurePieceType PLUTO_HEART_PIECE;
	public static StructurePieceType DEEDEE_ABYSS_PIECE;

	public static void register() {
		MERCURY_CRYPT_PIECE = Registry.register(Registries.STRUCTURE_PIECE, GalacticubeMod.id("mercury_crypt_piece"),
				(ctx, nbt) -> new MercuryCryptStructure.Piece(ctx.structureTemplateManager(), nbt));
		IO_FORGE_PIECE = Registry.register(Registries.STRUCTURE_PIECE, GalacticubeMod.id("io_forge_piece"),
				(ctx, nbt) -> new IoForgeStructure.Piece(ctx.structureTemplateManager(), nbt));
		EUROPA_TEMPLE_PIECE = Registry.register(Registries.STRUCTURE_PIECE, GalacticubeMod.id("europa_temple_piece"),
				(ctx, nbt) -> new EuropaTempleStructure.Piece(ctx.structureTemplateManager(), nbt));
		GANYMEDE_FORT_PIECE = Registry.register(Registries.STRUCTURE_PIECE, GalacticubeMod.id("ganymede_fort_piece"),
				(ctx, nbt) -> new GanymedeFortStructure.Piece(ctx.structureTemplateManager(), nbt));
		CALLISTO_TOMB_PIECE = Registry.register(Registries.STRUCTURE_PIECE, GalacticubeMod.id("callisto_tomb_piece"),
				(ctx, nbt) -> new CallistoTombStructure.Piece(ctx.structureTemplateManager(), nbt));
		ENCELADUS_LAB_PIECE = Registry.register(Registries.STRUCTURE_PIECE, GalacticubeMod.id("enceladus_lab_piece"),
				(ctx, nbt) -> new EnceladusLabyrinthStructure.Piece(ctx.structureTemplateManager(), nbt));
		TITAN_CITADEL_PIECE = Registry.register(Registries.STRUCTURE_PIECE, GalacticubeMod.id("titan_citadel_piece"),
				(ctx, nbt) -> new TitanCitadelStructure.Piece(ctx.structureTemplateManager(), nbt));
		// Wave 2
		MIRANDA_ABYSS_PIECE = Registry.register(Registries.STRUCTURE_PIECE, GalacticubeMod.id("miranda_abyss_piece"),
				(ctx, nbt) -> new MirandaAbyssStructure.Piece(ctx.structureTemplateManager(), nbt));
		ARIEL_BASTION_PIECE = Registry.register(Registries.STRUCTURE_PIECE, GalacticubeMod.id("ariel_bastion_piece"),
				(ctx, nbt) -> new ArielBastionStructure.Piece(ctx.structureTemplateManager(), nbt));
		TRITON_CRYPT_PIECE = Registry.register(Registries.STRUCTURE_PIECE, GalacticubeMod.id("triton_crypt_piece"),
				(ctx, nbt) -> new TritonCryptStructure.Piece(ctx.structureTemplateManager(), nbt));
		PLUTO_HEART_PIECE = Registry.register(Registries.STRUCTURE_PIECE, GalacticubeMod.id("pluto_heart_piece"),
				(ctx, nbt) -> new PlutoHeartStructure.Piece(ctx.structureTemplateManager(), nbt));
		DEEDEE_ABYSS_PIECE = Registry.register(Registries.STRUCTURE_PIECE, GalacticubeMod.id("deedee_abyss_piece"),
				(ctx, nbt) -> new DeedeeAbyssStructure.Piece(ctx.structureTemplateManager(), nbt));
	}
}
