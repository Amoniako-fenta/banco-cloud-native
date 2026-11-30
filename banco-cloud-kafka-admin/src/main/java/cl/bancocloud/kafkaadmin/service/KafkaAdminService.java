package cl.bancocloud.kafkaadmin.service;

import cl.bancocloud.kafkaadmin.dto.TopicRequest;
import org.apache.kafka.clients.admin.*;
import org.apache.kafka.common.config.ConfigResource;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Service
public class KafkaAdminService {

    private final AdminClient adminClient;

    public KafkaAdminService(AdminClient adminClient) {
        this.adminClient = adminClient;
    }

    public void createTopic(TopicRequest request) throws ExecutionException, InterruptedException {
        NewTopic newTopic = new NewTopic(request.name(), request.partitions(), request.replicationFactor());
        if (request.configs() != null && !request.configs().isEmpty()) {
            newTopic.configs(request.configs());
        }
        adminClient.createTopics(List.of(newTopic)).all().get();
    }

    public Set<String> listTopics() throws ExecutionException, InterruptedException {
        return adminClient.listTopics().names().get();
    }

    public Map<String, Object> describeTopic(String name) throws ExecutionException, InterruptedException {
        TopicDescription desc = adminClient.describeTopics(List.of(name)).allTopicNames().get().get(name);
        ConfigResource resource = new ConfigResource(ConfigResource.Type.TOPIC, name);
        Config config = adminClient.describeConfigs(List.of(resource)).all().get().get(resource);

        Map<String, String> configMap = config.entries().stream()
                .filter(e -> !e.isDefault())
                .collect(Collectors.toMap(ConfigEntry::name, ConfigEntry::value));

        List<Map<String, Object>> partitions = desc.partitions().stream().map(p -> {
            Map<String, Object> pm = new LinkedHashMap<>();
            pm.put("partition", p.partition());
            pm.put("leader", p.leader() != null ? p.leader().id() : -1);
            pm.put("replicas", p.replicas().stream().map(n -> n.id()).toList());
            pm.put("isr", p.isr().stream().map(n -> n.id()).toList());
            return pm;
        }).toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("name", desc.name());
        result.put("partitionCount", desc.partitions().size());
        result.put("partitions", partitions);
        result.put("customConfigs", configMap);
        return result;
    }

    public void updateTopicConfig(String name, Map<String, String> configs) throws ExecutionException, InterruptedException {
        ConfigResource resource = new ConfigResource(ConfigResource.Type.TOPIC, name);
        List<AlterConfigOp> ops = configs.entrySet().stream()
                .map(e -> new AlterConfigOp(new ConfigEntry(e.getKey(), e.getValue()), AlterConfigOp.OpType.SET))
                .toList();
        adminClient.incrementalAlterConfigs(Map.of(resource, ops)).all().get();
    }

    public void deleteTopic(String name) throws ExecutionException, InterruptedException {
        adminClient.deleteTopics(List.of(name)).all().get();
    }

    public List<Map<String, Object>> listConsumerGroups() throws ExecutionException, InterruptedException {
        Collection<ConsumerGroupListing> groups = adminClient.listConsumerGroups().all().get();
        return groups.stream().map(g -> Map.<String, Object>of(
                "groupId", g.groupId(),
                "state", g.state().map(Enum::name).orElse("UNKNOWN")
        )).toList();
    }

    public Map<String, Object> describeConsumerGroup(String groupId) throws ExecutionException, InterruptedException {
        ConsumerGroupDescription desc = adminClient.describeConsumerGroups(List.of(groupId))
                .all().get().get(groupId);

        List<Map<String, Object>> members = desc.members().stream().map(m -> {
            Map<String, Object> mm = new LinkedHashMap<>();
            mm.put("consumerId", m.consumerId());
            mm.put("clientId", m.clientId());
            mm.put("host", m.host());
            mm.put("assignedPartitions", m.assignment().topicPartitions().stream()
                    .map(tp -> tp.topic() + "-" + tp.partition()).toList());
            return mm;
        }).toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("groupId", desc.groupId());
        result.put("state", desc.state().name());
        result.put("coordinator", desc.coordinator() != null ? desc.coordinator().id() : -1);
        result.put("membersCount", members.size());
        result.put("members", members);
        return result;
    }
}