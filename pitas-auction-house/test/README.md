# Testing pitas-auction-house

When testing software, it is a common practice to split the levels of testing. This applies to both in classical and agile software development (see [Agile Testing](https://link.springer.com/book/10.1007/978-3-030-73209-7)) processes. The following document describes the system (i.e. higher level API) tests for the pitas-auction-house.

At time of writing, the functionalit provided in this folder and readme is targeted at maintainers of the repository, e.g. teaching assistants. **The content in `pitas-auction-house/test/` is not relevant to for any assignments or exam questions**. Curious students who are running a Unix-like system that has docker installed are invited to have a look around.


## Why Using Ansible?

According to (Wikipedia)[https://en.wikipedia.org/wiki/Ansible_(software)], Ansible is

> a suite of software tools that enables infrastructure as code. It is open-source and the suite includes software provisioning, configuration management, and application deployment functionality.

Using it in a testing context seems to bit a of misuse. However, it allows to spin up systems quickly and automatically. For instance, it already provides everything that is necessary to deploy containers, check the result of the deployment and do http requests. It is more efficient to use what is already available instead of implementing this agina in e.g. Python and/or shell scripts.

## How to Run Ansible

Use the accompanied poetry files to create a virtual Python environment:

```shell
cd pitas-auction-house/test
poetry install
poetry run ansible
# or
poetry shell
ansible
```

If you are using VS Code, set the correct python interpreter, if you want to use any Ansible extension.

!!! To use Ansbible, make sure that you hosts are reachable, e.g. be in the same network.

See:
- [Ansible](https://www.ansible.com/)
- [Poetry](https://python-poetry.org/docs/)

## How to Run the System Tests

```shell
cd pitas-auction-house/test
ansible-playbook play_pitas_action_house_tests.yml --connection=local
```