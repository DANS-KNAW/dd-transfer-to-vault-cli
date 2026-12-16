/*
 * Copyright (C) 2026 DANS - Data Archiving and Networked Services (info@dans.knaw.nl)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package nl.knaw.dans.transfercli;

import io.dropwizard.client.JerseyClientConfiguration;
import nl.knaw.dans.transfercli.config.DdTransferToVaultCliConfig;
import nl.knaw.dans.transfercli.config.TransferToVaultConfig;
import org.junit.jupiter.api.Test;
import picocli.AutoComplete;
import picocli.CommandLine;

import java.net.URI;
import java.util.Arrays;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class DdTransferToVaultCliPipelineCompletionTest {

    private static CommandLine commandLineWithPipelines(String... names) {
        var config = new DdTransferToVaultCliConfig();
        config.setPipelines(Arrays.stream(names).collect(Collectors.toMap(Function.identity(), name -> {
            var pipeline = new TransferToVaultConfig();
            pipeline.setUrl(URI.create("http://localhost:20355/"));
            pipeline.setHttpClient(new JerseyClientConfiguration());
            return pipeline;
        })));
        var cli = new DdTransferToVaultCli();
        var commandLine = new CommandLine(cli);
        cli.configureCommandLine(commandLine, config);
        return commandLine;
    }

    @Test
    void the_configured_pipelines_are_the_completion_candidates_of_the_pipeline_option() {
        var commandLine = commandLineWithPipelines("vaas", "dans");

        assertThat(commandLine.getCommandSpec().findOption("-p").completionCandidates()).containsExactly("dans", "vaas");
    }

    @Test
    void the_generated_completion_script_completes_the_configured_pipelines() {
        var commandLine = commandLineWithPipelines("vaas", "dans");

        var script = AutoComplete.bash("transfer", commandLine);

        assertThat(script).contains("pipeline_option_args=(\"dans\" \"vaas\")");
    }

    @Test
    void the_help_lists_the_configured_pipelines() {
        var commandLine = commandLineWithPipelines("vaas", "dans");

        // The help wraps the description, so compare it without the line breaks and the indentation
        assertThat(commandLine.getUsageMessage().replaceAll("\\s+", " ")).contains("Configured pipelines: dans, vaas.");
    }

    @Test
    void a_pipeline_that_is_not_configured_is_still_accepted_by_the_parser() {
        var commandLine = commandLineWithPipelines("dans");

        commandLine.parseArgs("-p", "unknown", "status");

        // The option is bound to the field of the original option, so the value read through it is the value of that field
        assertThat(commandLine.getCommandSpec().findOption("-p").<String> getValue()).isEqualTo("unknown");
    }
}
