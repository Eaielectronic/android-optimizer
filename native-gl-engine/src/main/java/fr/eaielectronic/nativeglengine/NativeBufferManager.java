package fr.eaielectronic.nativeglengine;

import java.nio.ByteBuffer;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class NativeBufferManager {
    private static boolean initialized = false;

    private static native boolean nativeInitArena(long poolSizeMB);
    private static native void nativeDestroyArena();
    private static native ByteBuffer nativeAllocate(long sizeBytes, String tag);
    private static native void nativeFree(ByteBuffer buffer);

    private static final int CHUNK_BUFFER_SIZE = 2 * 1024 * 1024;
    private static final Queue<ByteBuffer> chunkPool = new ConcurrentLinkedQueue<>();

    public static void init(long poolSizeMB) {
        if (initialized) return;
        try {
            boolean success = nativeInitArena(poolSizeMB);
            if (success) {
                System.out.println("[NativeBufferManager] OffHeapArena " + poolSizeMB + "MB allouée avec succès.");
                initialized = true;
            } else {
                System.err.println("[NativeBufferManager] ECHEC: Impossible d'allouer l'OffHeapArena !");
            }
        } catch (UnsatisfiedLinkError e) {
            System.err.println("[NativeBufferManager] Erreur JNI lors de l'initialisation: " + e.getMessage());
        }
    }

    public static boolean isInitialized() {
        return initialized;
    }

    public static ByteBuffer acquireChunkBuffer() {
        if (!initialized) {
            return ByteBuffer.allocateDirect(CHUNK_BUFFER_SIZE);
        }

        ByteBuffer buf = chunkPool.poll();
        if (buf == null) {
            buf = nativeAllocate(CHUNK_BUFFER_SIZE, "ChunkData");
            if (buf == null) {
                System.err.println("[NativeBufferManager] Arène pleine ! Fallback sur ByteBuffer standard.");
                return ByteBuffer.allocateDirect(CHUNK_BUFFER_SIZE);
            }
        }
        buf.clear();
        return buf;
    }

    public static void releaseChunkBuffer(ByteBuffer buf) {
        if (!initialized) return;

        if (buf != null && buf.isDirect() && buf.capacity() == CHUNK_BUFFER_SIZE) {
            chunkPool.offer(buf);
        }
    }

    public static ByteBuffer allocateCustom(long sizeBytes, String tag) {
        if (!initialized) return ByteBuffer.allocateDirect((int)sizeBytes);
        ByteBuffer buf = nativeAllocate(sizeBytes, tag);
        return (buf != null) ? buf : ByteBuffer.allocateDirect((int)sizeBytes);
    }

    public static void freeCustom(ByteBuffer buf) {
        if (initialized && buf != null && buf.isDirect()) {
            nativeFree(buf);
        }
    }

    public static void destroy() {
        if (!initialized) return;

        ByteBuffer buf;
        while ((buf = chunkPool.poll()) != null) {
            nativeFree(buf);
        }
        nativeDestroyArena();
        initialized = false;
    }
}
