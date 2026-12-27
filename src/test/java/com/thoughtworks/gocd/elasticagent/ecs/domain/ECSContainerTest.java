/*
 * Copyright 2022 Thoughtworks, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.thoughtworks.gocd.elasticagent.ecs.domain;

import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.ecs.model.ContainerDefinition;
import software.amazon.awssdk.services.ecs.model.KeyValuePair;
import software.amazon.awssdk.services.ecs.model.LogConfiguration;
import software.amazon.awssdk.services.ecs.model.Task;
import software.amazon.awssdk.services.ecs.model.TaskDefinition;

import java.util.Map;

import static com.thoughtworks.gocd.elasticagent.ecs.Constants.LABEL_JOB_IDENTIFIER;
import static org.assertj.core.api.Assertions.assertThat;

class ECSContainerTest {
    @Test
    void shouldMaskSensitiveValues() {
        ContainerDefinition containerDefinition = ContainerDefinition.builder()
                .privileged(false)
                .dockerLabels(Map.of(LABEL_JOB_IDENTIFIER, new JobIdentifier().toJson()))
                .environment(
                        KeyValuePair.builder().name("DEPLOY_TOKEN").value("some-token").build(),
                        KeyValuePair.builder().name("OTHER").value("value").build())
                .logConfiguration(LogConfiguration.builder().logDriver("splunk").options(Map.of("splunk-token", "some-token", "splunk-index", "main")).build())
                .build();

        ECSContainer container = new ECSContainer(
                Task.builder().taskArn("task-arn/name").build(),
                TaskDefinition.builder().containerDefinitions(containerDefinition).build());

        assertThat(container.getEnvironments()).isEqualTo(Map.of("DEPLOY_TOKEN", "****", "OTHER", "value"));
        assertThat(container.getLogOptions()).isEqualTo(Map.of("splunk-token", "****", "splunk-index", "main"));
    }
}
