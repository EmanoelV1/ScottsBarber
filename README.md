# Scotts Barber

Aplicativo móvel nativo para Android desenvolvido com **Kotlin**, **Jetpack Compose** e **Supabase**, projetado para o agendamento inteligente de horários em barbearias, controle de agenda de profissionais e gerenciamento completo de produtos em tempo real.

---

## Resumo e Contexto do Projeto

O **Scotts Barber** é um projeto acadêmico da disciplina de **Desenvolvimento para Dispositivos Móveis**, pensado para **dinamizar o atendimento ao cliente e proporcionar mais controle aos barbeiros**.

Na prática, a plataforma elimina filas de espera e falhas no agendamento manual: o cliente escolhe o dia, o horário disponível, o profissional, produtos adicionais e descreve previamente o corte desejado, enquanto o barbeiro visualiza toda a sua agenda organizada e administra o catálogo de produtos do estabelecimento em tempo real.

---

## Tecnologias Utilizadas

O projeto foi construído utilizando as tecnologias modernas recomendadas para o desenvolvimento Android:

* **Kotlin:** Linguagem de programação principal.
* **Jetpack Compose:** Construção moderna das telas e interface de usuário declarativa.
* **Material 3:** Componentes visuais (`DatePicker`, `TopAppBar`, `Cards`, `NavigationBar`, `FilterChip`, `AlertDialog`) e identidade visual personalizada (Vinho e Branco).
* **Navigation Compose:** Gerenciamento de rotas e transição fluida entre as 6 telas do aplicativo por meio da barra inferior (`BarraNavegacao`).
* **Supabase Auth (GoTrue):** Gerenciamento seguro de autenticação (Login e Cadastro por E-mail/Senha) com controle de perfis (**Cliente** e **Administrador/Barbeiro**).
* **Supabase Postgrest:** Banco de dados relacional PostgreSQL em nuvem para armazenamento e sincronização das entidades `perfis`, `servicos`, `produtos` e `agendamentos`.
* **Arquitetura MVVM & StateFlow:** Separação clara de responsabilidades em camadas (`model`, `remote`, `repository`, `util`, `viewmodel`, `ui`) com feedback visual de carregamento, erro e lista vazia.
* **Gradle / Kotlin Coroutines & Serialization:** Gerenciamento de dependências, serialização JSON e processamento assíncrono.

---

## Funcionalidades

* **Autenticação e Perfis de Acesso:** Tela de login e cadastro integrada ao Supabase Auth com validação de formulários e separação de permissões entre **Cliente** e **Barbeiro/Administrador**.
* **Tela Inicial Personalizada (Home):** Exibe saudação dinâmica com o nome do usuário logado e destaca o próximo agendamento ativo (ou informa caso não haja horários marcados), além de apresentar a tabela de serviços e durações.
* **Agendamento Inteligente com Validação de Data e Hora:** Seleção visual de dias via calendário (`DatePickerDialog`) com bloqueio de datas passadas e grade dinâmica de horários comerciais (08h às 18h, em intervalos de 30 minutos) que oculta automaticamente horários já expirados no dia atual.
* **Regra de Duração e Prevenção de Conflitos:** Ocupa 1 horário (30 min) para serviços padrão e bloqueia automaticamente 2 horários consecutivos (60 min) para **Progressiva** e **Tingir o Cabelo (Luzes)**, impedindo que dois clientes reservem o mesmo horário e reabrindo a vaga imediatamente em caso de cancelamento.
* **Personalização Prévia do Atendimento:** Permite ao cliente selecionar produtos adicionais da barbearia e descrever previamente o estilo de corte ou barba desejado.
* **Gestão de Agenda (CRUD Completo):** Clientes podem criar, visualizar, reagendar/editar e cancelar seus horários; barbeiros visualizam todos os detalhes dos clientes agendados e podem cancelar atendimentos.
* **Catálogo e CRUD de Produtos:** Aba dedicada aos produtos da barbearia, permitindo que administradores cadastrem, editem e excluam itens disponíveis para venda ou inclusão nos agendamentos.

---

## Estrutura do Projeto (Arquitetura MVVM)

* **`data/model`:** Classes de dados serializáveis (`Perfil`, `Servico`, `Produto`, `Agendamento`).
* **`data/remote`:** Configuração e inicialização do cliente `SupabaseModule`.
* **`data/repository`:** Camada de comunicação com o Supabase (`BarbeariaRepository`) isolando consultas, inserções, atualizações e exclusões.
* **`data/util`:** Regras de negócio para cálculo de disponibilidade de horários (`HorarioUtils`).
* **`viewmodel`:** Gerenciamento de estado da interface via `StateFlow` (`BarbeariaViewModel` e `BarbeariaUiState`).
* **`ui/screens` & `ui/navigation`:** Telas declarativas em Compose (`LoginScreen`, `CadastroScreen`, `HomeScreen`, `AgendamentosScreen`, `NovoAgendamentoScreen`, `ProdutosScreen`) e barra de navegação inferior (`BarraNavegacao`).
```[cite: 1, 3, 4, 12]
