(ns calculadora-frontend.core
  (:require [calculadora-frontend.cliente :as cliente]))

(defn- ler [msg]
  (print msg)
  (flush)
  (read-line))

(defn- exibir [msg]
  (println msg))

(defn- opcao-cadastrar-usuario []
  (exibir "\n--- Cadastrar Usuário ---")
  (let [nome   (ler "Nome: ")
        altura (Double/parseDouble (ler "Altura (ex: 1.75): "))
        peso   (Double/parseDouble (ler "Peso (kg): "))
        idade  (Integer/parseInt   (ler "Idade: "))
        sexo   (ler "Sexo (M/F): ")
        res    (cliente/registrar-usuario nome altura peso idade sexo)]
    (exibir (str "\n✓ " res))))

(defn- opcao-consultar-usuario []
  (exibir "\n--- Consultar Usuário ---")
  (let [usuario (cliente/obter-usuario)]
    (if (contains? usuario :mensagem)
      (exibir (:mensagem usuario))
      (do
        (exibir (str "  Nome   : " (:nome usuario)))
        (exibir (str "  Altura : " (:altura usuario) " m"))
        (exibir (str "  Peso   : " (:peso usuario) " kg"))
        (exibir (str "  Idade  : " (:idade usuario) " anos"))
        (exibir (str "  Sexo   : " (:sexo usuario)))))))

(defn- submenu-perfil []
  (exibir "\n--- Perfil ---")
  (exibir "1. Cadastrar")
  (exibir "2. Consultar")
  (exibir "0. Voltar")
  (let [opcao (ler "Escolha: ")]
    (cond
      (= opcao "1") (opcao-cadastrar-usuario)
      (= opcao "2") (opcao-consultar-usuario)
      (= opcao "0") nil
      :else         (exibir "Opção inválida."))))

(defn- opcao-registrar-alimento []
  (exibir "\n--- Registrar Alimento ---")
  (let [descricao  (ler "Alimento (em inglês, ex: rice): ")
        quantidade (Integer/parseInt (ler "Quantidade (g): "))
        data       (ler "Data (YYYY-MM-DD): ")
        res        (cliente/registrar-alimento descricao quantidade data)]
    (exibir (str "\n✓ Registrado: " (:descricao res)
                 " | " (:quantidade res) "g"
                 " | " (:calorias res) " kcal"
                 " | " (:data res)))))

(defn- opcao-registrar-atividade []
  (exibir "\n--- Registrar Atividade Física ---")
  (let [descricao (ler "Atividade (em inglês, ex: running): ")
        duracao   (Integer/parseInt (ler "Duração (minutos): "))
        data      (ler "Data (YYYY-MM-DD): ")
        res       (cliente/registrar-atividade descricao duracao data)]
    (exibir (str "\n✓ Registrado: " (:descricao res)
                 " | " (:duracao res) " min"
                 " | " (:calorias res) " kcal gastas"
                 " | " (:data res)))))

(defn- exibir-transacoes [transacoes]
  (when (seq transacoes)
    (let [t (first transacoes)]
      (exibir (str "  [" (:tipo t) "] "
                   (:descricao t)
                   " | " (:calorias t) " kcal"
                   " | " (:data t))))
    (recur (rest transacoes))))

(defn- opcao-extrato []
  (exibir "\n--- Extrato de Transações ---")
  (let [inicio     (ler "Data início (YYYY-MM-DD): ")
        fim        (ler "Data fim (YYYY-MM-DD): ")
        transacoes (cliente/obter-extrato inicio fim)]
    (if (empty? transacoes)
      (exibir "Nenhuma transação encontrada.")
      (exibir-transacoes transacoes))))

(defn- opcao-saldo []
  (exibir "\n--- Saldo Calórico ---")
  (let [inicio (ler "Data início (YYYY-MM-DD): ")
        fim    (ler "Data fim (YYYY-MM-DD): ")
        saldo  (cliente/obter-saldo inicio fim)]
    (exibir (str "\n  Calorias ingeridas : " (:calorias-ingeridas saldo)))
    (exibir (str "  Calorias gastas    : " (:calorias-gastas saldo)))
    (exibir (str "  Saldo              : " (:saldo saldo) " kcal"))))

;; ── Menu principal ─────────────────────────────────────────────────────────────

(defn- exibir-menu []
  (exibir "\n=============================")
  (exibir "   CALCULADORA DE CALORIAS  ")
  (exibir "=============================")
  (exibir "1. Perfil")
  (exibir "2. Registrar alimento")
  (exibir "3. Registrar atividade física")
  (exibir "4. Ver extrato")
  (exibir "5. Ver saldo calórico")
  (exibir "0. Sair")
  (exibir "============================="))

(defn- executar-opcao [opcao]
  (cond
    (= opcao "1") (submenu-perfil)
    (= opcao "2") (opcao-registrar-alimento)
    (= opcao "3") (opcao-registrar-atividade)
    (= opcao "4") (opcao-extrato)
    (= opcao "5") (opcao-saldo)
    (= opcao "0") nil
    :else         (exibir "Opção inválida.")))

(defn- menu-loop []
  (exibir-menu)
  (let [opcao (ler "Escolha uma opção: ")]
    (when (not= opcao "0")
      (executar-opcao opcao)
      (recur))))

(defn -main [& args]
  (exibir "Iniciando Calculadora de Calorias...")
  (menu-loop)
  (exibir "Até logo!"))