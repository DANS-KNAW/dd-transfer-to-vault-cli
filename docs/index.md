dd-transfer-to-vault-cli
=========================

Provides the `transfer` command to interact with `dd-transfer-to-vault` service via its [REST API]{:target=_blank}.

SYNOPSIS
--------

```bash
transfer -p <pipeline> flush-work-to-vault
transfer -p <pipeline> status [ -a | --all-batches ]
```

For more information on a subcommand use:

```bash
transfer <subcommand> --help
```

### Command line completion

`transfer generate-completion` prints a bash completion script for the CLI. Besides the commands and options, it completes the value of `-p`/
`--pipeline` with the names of the pipelines in the configuration file of the user who runs it. These names are fixed in the script, so after adding
or removing a pipeline, generate and install the script again, e.g.:

```bash
transfer generate-completion > /etc/bash_completion.d/transfer-completion.sh
```

`transfer --help` also lists the configured pipelines.

[REST API]: {{ transfer_to_vault_api }}