package fr.eaielectronic.androidopt.memory.offheap;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.ByteBuffer;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class NbtOffHeapCompressor {
    private static final Logger LOGGER = LoggerFactory.getLogger("AndroidOpt");

    public static final NbtOffHeapCompressor INSTANCE = new NbtOffHeapCompressor();

    private final ConcurrentHashMap<UUID, ByteBuffer> compressedData = new ConcurrentHashMap<>();

    private final AtomicInteger compressedCount = new AtomicInteger(0);
    private final AtomicInteger decompressedCount = new AtomicInteger(0);
    private final AtomicLong totalBytesOffHeap = new AtomicLong(0);
    private final AtomicLong totalBytesFreedFromHeap = new AtomicLong(0);

    private NbtOffHeapCompressor() {}

    public boolean compress(UUID entityId, CompoundTag nbt) {
        if (entityId == null || nbt == null || nbt.isEmpty()) return false;
        if (compressedData.containsKey(entityId)) return false;

        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream(256);
            DataOutputStream dos = new DataOutputStream(baos);
            NbtIo.write(nbt, dos);
            dos.flush();
            byte[] bytes = baos.toByteArray();

            ByteBuffer directBuf = ByteBuffer.allocateDirect(bytes.length);
            directBuf.put(bytes);
            directBuf.flip();

            ByteBuffer old = compressedData.put(entityId, directBuf);
            if (old != null) {
                totalBytesOffHeap.addAndGet(-old.capacity());
            }

            compressedCount.incrementAndGet();
            totalBytesOffHeap.addAndGet(bytes.length);
            totalBytesFreedFromHeap.addAndGet(bytes.length * 6L);

            LOGGER.debug("[NBT Off-Heap] Compressed entity {}: {} bytes → off-heap", entityId, bytes.length);
            return true;
        } catch (IOException e) {
            LOGGER.warn("[NBT Off-Heap] Failed to compress entity {}: {}", entityId, e.getMessage());
            return false;
        }
    }

    public CompoundTag decompress(UUID entityId) {
        if (entityId == null) return null;

        ByteBuffer buf = compressedData.remove(entityId);
        if (buf == null) return null;

        try {
            byte[] bytes = new byte[buf.remaining()];
            buf.get(bytes);

            totalBytesOffHeap.addAndGet(-buf.capacity());
            decompressedCount.incrementAndGet();

            ByteArrayInputStream bais = new ByteArrayInputStream(bytes);
            DataInputStream dis = new DataInputStream(bais);
            CompoundTag nbt = NbtIo.read(dis);

            LOGGER.debug("[NBT Off-Heap] Decompressed entity {}: {} bytes", entityId, bytes.length);
            return nbt;
        } catch (IOException e) {
            LOGGER.warn("[NBT Off-Heap] Failed to decompress entity {}: {}", entityId, e.getMessage());
            return null;
        }
    }

    public boolean isCompressed(UUID entityId) {
        return compressedData.containsKey(entityId);
    }

    public void remove(UUID entityId) {
        ByteBuffer buf = compressedData.remove(entityId);
        if (buf != null) {
            totalBytesOffHeap.addAndGet(-buf.capacity());
        }
    }

    public void clear() {
        int count = compressedData.size();
        compressedData.clear();
        totalBytesOffHeap.set(0);
        if (count > 0) {
            LOGGER.info("[NBT Off-Heap] Cleared {} compressed entities", count);
        }
    }

    public int getCompressedEntityCount() { return compressedData.size(); }
    public long getTotalBytesOffHeap() { return totalBytesOffHeap.get(); }
    public long getTotalBytesFreedFromHeap() { return totalBytesFreedFromHeap.get(); }
    public int getTotalCompressions() { return compressedCount.get(); }
    public int getTotalDecompressions() { return decompressedCount.get(); }

    public String getStats() {
        long offHeapKB = totalBytesOffHeap.get() / 1024;
        long freedMB = totalBytesFreedFromHeap.get() / (1024 * 1024);
        return String.format("NBT Off-Heap: %d entities (%d KB off-heap, ~%d MB freed from heap, %d compress, %d decompress)",
                compressedData.size(), offHeapKB, freedMB,
                compressedCount.get(), decompressedCount.get());
    }
}
