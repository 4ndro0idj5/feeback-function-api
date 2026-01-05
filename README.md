# 📡 Sistema de Feedback Serverless

Sistema desenvolvido com o objetivo de coletar e processar avaliações acadêmicas de forma automatizada, escalável e com baixo acoplamento, utilizando arquitetura serverless na plataforma Microsoft Azure. A aplicação foi implementada em **Java 21** com o framework **Quarkus** e utiliza serviços em nuvem no modelo **Platform as a Service (PaaS)**.

---

## 📘 1. Descrição Geral

O sistema permite o envio de feedbacks sobre cursos acadêmicos, registrando-os em um banco de dados PostgreSQL gerenciado. Caso o feedback seja marcado como *urgente*, ele é encaminhado para uma fila de mensagens e dispara automaticamente uma notificação por e-mail. Além disso, o sistema executa semanalmente uma rotina de análise que consolida indicadores estatísticos dos feedbacks registrados.

---

## 🏗 2. Arquitetura da Aplicação

A solução é composta pelos seguintes serviços principais na Azure:

- ⚙ **Azure Functions** — execução das funções serverless
- 🗄 **Azure Database for PostgreSQL** — persistência dos dados
- 📩 **Azure Storage Queue** — processamento assíncrono de feedbacks urgentes
- ✉ **Azure Communication Services** — envio de notificações por e-mail
- 🔍 **Application Insights** — monitoramento e telemetria
- 📦 **Resource Group dedicado** — organização e governança dos recursos

A arquitetura foi planejada com foco em:

✔ escalabilidade automática  
✔ baixo custo operacional  
✔ isolamento de recursos  
✔ rastreabilidade e governança

---

## ☁ 3. Implantação em Nuvem

O processo de deploy consiste em:

1. Criação de um **Resource Group** no Azure
2. Provisionamento do **Function App (Java 21 + Quarkus)**
3. Configuração do **PostgreSQL gerenciado**
4. Criação da fila `feedback-urgente` no **Storage Queue**
5. Ativação do **Azure Communication Services**
6. Definição das variáveis de ambiente (credenciais e conexões)
7. Publicação do pacote via **Maven + Azure Functions Plugin**

O uso de serviços PaaS elimina a necessidade de gerenciamento de servidores, garantindo **alta disponibilidade e elasticidade automática**.

---

## 🔎 4. Monitoramento

O monitoramento operacional é realizado com **Application Insights**, permitindo:

📊 análise de desempenho  
⚠ identificação de falhas  
📡 rastreamento de requisições  
📁 auditoria de logs  
📈 métricas em tempo real

Além disso, os serviços associados (banco, filas e infraestrutura serverless) também fornecem métricas nativas via Azure Portal, possibilitando avaliação contínua da saúde da aplicação.

Esse mecanismo de telemetria contribui para:

✔ governança técnica  
✔ prevenção de incidentes  
✔ melhoria contínua  
✔ confiabilidade do ambiente

---

## 🧩 5. Funções Serverless

A solução inclui três funções principais:

### 🔹 Feedback Function — *(HTTP Trigger)*
Recebe o feedback enviado pelo usuário, registra no banco de dados e, caso marcado como urgente, publica a mensagem na fila de processamento.

### 🔹 Notification Function — *(Queue Trigger)*
Processa mensagens da fila `feedback-urgente` e envia automaticamente um e-mail de alerta.

### 🔹 Weekly Report Function — *(Timer Trigger)*
Executa semanalmente uma consolidação estatística dos feedbacks armazenados.

---

## 🛠 Tecnologias Utilizadas

- Java 21
- Quarkus
- Azure Functions
- Azure PostgreSQL
- Azure Storage Queue
- Azure Communication Services
- Application Insights
- Maven

---

## 🎯 Objetivo do Projeto

Este projeto foi desenvolvido com finalidade **acadêmica**, demonstrando:

✔ aplicação prática de arquitetura serverless  
✔ uso de serviços gerenciados em nuvem  
✔ boas práticas de escalabilidade e desacoplamento  
✔ automação de processamento assíncrono

---

## 📽 Vídeo Demonstrativo

🔗 *https://youtu.be/b8CDv5W4U88?si=_6j9s69xFbIT9H94*

---

## 📚 Autor

**Anderson L. Argollo**  
Projeto desenvolvido para avaliação em curso de pós-graduação.

---

## 📄 Licença

Este projeto pode ser utilizado para fins acadêmicos e de estudo.

---


