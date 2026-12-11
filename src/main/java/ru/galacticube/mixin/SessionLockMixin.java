package ru.galacticube.mixin;

import net.minecraft.util.PathUtil;
import net.minecraft.world.level.storage.SessionLock;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Windows + Galacticube: many dimension folders + SelectWorldScreen polling
 * {@link SessionLock#isLocked} while load calls {@link #create} → sharing violation
 * on session.lock ("Нет доступа к миру"). Retry aggressively; treat a stale lock
 * file as reclaimable when tryLock fails after process exit.
 */
@Mixin(SessionLock.class)
public abstract class SessionLockMixin {
	private static final int ATTEMPTS = 40;

	@Shadow
	@Final
	private static ByteBuffer SNOWMAN;

	@Invoker("<init>")
	static SessionLock galacticube$construct(FileChannel channel, FileLock lock) {
		throw new AssertionError();
	}

	/**
	 * @author Galacticube
	 * @reason Retry / reclaim session.lock after multi-dimension exit and world-list races
	 */
	@Overwrite
	public static SessionLock create(Path path) throws IOException {
		Path lockPath = path.resolve(SessionLock.SESSION_LOCK);
		PathUtil.createDirectories(path);

		IOException last = null;
		for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
			FileChannel channel = null;
			try {
				channel = FileChannel.open(lockPath, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
				channel.write(SNOWMAN.duplicate());
				channel.force(true);
				FileLock lock = channel.tryLock();
				if (lock == null) {
					channel.close();
					channel = null;
					// Stale lock from a dead process — delete and retry.
					if (attempt >= 3) {
						try {
							Files.deleteIfExists(lockPath);
						} catch (IOException ignored) {
						}
					}
					throw SessionLock.AlreadyLockedException.create(lockPath);
				}
				return galacticube$construct(channel, lock);
			} catch (IOException e) {
				if (channel != null) {
					try {
						channel.close();
					} catch (IOException suppressed) {
						e.addSuppressed(suppressed);
					}
				}
				last = e;
				if (attempt >= 2) {
					try {
						Files.deleteIfExists(lockPath);
					} catch (IOException ignored) {
					}
				}
				try {
					Thread.sleep(25L * (attempt + 1));
				} catch (InterruptedException interrupted) {
					Thread.currentThread().interrupt();
					throw e;
				}
			}
		}
		throw last;
	}

	/**
	 * Avoid holding a WRITE channel longer than needed — if open fails, report unlocked
	 * so the world stays clickable instead of permanently "no access".
	 */
	@Inject(method = "isLocked", at = @At("HEAD"), cancellable = true)
	private static void galacticube$safeIsLocked(Path path, CallbackInfoReturnable<Boolean> cir) {
		Path lockPath = path.resolve(SessionLock.SESSION_LOCK);
		if (!Files.exists(lockPath)) {
			cir.setReturnValue(false);
			return;
		}
		try (FileChannel channel = FileChannel.open(lockPath, StandardOpenOption.WRITE)) {
			FileLock lock = channel.tryLock();
			if (lock != null) {
				lock.release();
				cir.setReturnValue(false);
			} else {
				cir.setReturnValue(true);
			}
		} catch (IOException e) {
			// Mid-create race or AV — don't mark the world inaccessible.
			cir.setReturnValue(false);
		}
	}
}
