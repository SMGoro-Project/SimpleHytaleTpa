package re.imc.hytale.tpa.commands;

import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public class TpaRequestRepository {

    private final Map<UUID, Map<UUID, ExpiredTimeInfo>> senderIndex = new ConcurrentHashMap<>();
    private final Map<UUID, Map<UUID, ExpiredTimeInfo>> targetIndex = new ConcurrentHashMap<>();

    public boolean save(UUID senderId, UUID targetId, long timeoutSeconds) {
        deleteExpired();
        if (find(senderId, targetId).isPresent()) {
            return false;
        }

        ExpiredTimeInfo expiredAt = new ExpiredTimeInfo(timeoutSeconds, TimeUnit.SECONDS);
        senderIndex.computeIfAbsent(senderId, v -> new ConcurrentHashMap<>()).put(targetId, expiredAt);
        targetIndex.computeIfAbsent(targetId, v -> new ConcurrentHashMap<>()).put(senderId, expiredAt);
        return true;
    }

    public Optional<ExpiredTimeInfo> find(UUID senderId, UUID targetId) {
        deleteExpired();
        Map<UUID, ExpiredTimeInfo> requests = senderIndex.get(senderId);
        if (requests == null) {
            return Optional.empty();
        }

        ExpiredTimeInfo expiredAt = requests.get(targetId);
        return Optional.ofNullable(expiredAt);
    }

    public boolean delete(UUID senderId, UUID targetId) {
        deleteExpired();
        if (find(senderId, targetId).isEmpty()) {
            return false;
        }

        Optional.ofNullable(senderIndex.get(senderId)).ifPresent(map -> map.remove(targetId));
        Optional.ofNullable(targetIndex.get(targetId)).ifPresent(map -> map.remove(senderId));
        return true;
    }

    public boolean deleteAllBySenderId(UUID senderId) {
        deleteExpired();
        Map<UUID, ExpiredTimeInfo> targets = senderIndex.remove(senderId);
        if (targets == null || targets.isEmpty()) {
            return false;
        }

        for (UUID targetId : targets.keySet()) {
            Optional.ofNullable(targetIndex.get(targetId)).ifPresent(map -> map.remove(senderId));
        }

        return true;
    }

    public boolean deleteAllByTargetId(UUID targetId) {
        deleteExpired();
        Map<UUID, ExpiredTimeInfo> senders = targetIndex.remove(targetId);
        if (senders == null || senders.isEmpty()) {
            return false;
        }
        
        for (UUID senderId : senders.keySet()) {
            Optional.ofNullable(senderIndex.get(senderId)).ifPresent(map -> map.remove(targetId));
        }

        return true;
    }

    public Map<UUID, ExpiredTimeInfo> findAllByTargetId(UUID targetId) {
        deleteExpired();
        return targetIndex.getOrDefault(targetId, new ConcurrentHashMap<>());
    }

    public Map<UUID, ExpiredTimeInfo> findAllBySenderId(UUID senderId) {
        deleteExpired();
        return senderIndex.getOrDefault(senderId, new ConcurrentHashMap<>());
    }

    public Optional<UUID> findFirstSenderByTargetId(UUID targetId) {
        deleteExpired();
        return targetIndex.getOrDefault(targetId, new ConcurrentHashMap<>()).entrySet().stream()
                .max(Comparator.comparingLong(e -> e.getValue().getCreatedAt()))
                .map(Map.Entry::getKey);
    }

    public Optional<UUID> findFirstTargetBySenderId(UUID senderId) {
        deleteExpired();
        return senderIndex.getOrDefault(senderId, new ConcurrentHashMap<>()).entrySet().stream()
                .max(Comparator.comparingLong(e -> e.getValue().getCreatedAt()))
                .map(Map.Entry::getKey);
    }

    public void deleteExpired() {
        senderIndex.forEach((senders, targets) -> targets.entrySet().removeIf(entry -> entry.getValue().isExpired()));
        targetIndex.forEach((targets, senders) -> senders.entrySet().removeIf(entry -> entry.getValue().isExpired()));
        senderIndex.entrySet().removeIf(entry -> entry.getValue().isEmpty());
        targetIndex.entrySet().removeIf(entry -> entry.getValue().isEmpty());
    }
    
    public static final class ExpiredTimeInfo {
        private final long createdAt;
        private final long expiredAt;
        
        private ExpiredTimeInfo(long expiredTime, TimeUnit timeUnit) {
            this.createdAt = System.currentTimeMillis();
            this.expiredAt = this.createdAt + timeUnit.toMillis(expiredTime);
        }
        
        public long getCreatedAt() {
            return createdAt;
        }
        
        public long getExpiredAt() {
            return expiredAt;
        }

        public boolean isExpired() {
            return System.currentTimeMillis() > expiredAt;
        }
    }



}
