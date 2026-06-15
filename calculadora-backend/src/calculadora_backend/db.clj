(ns calculadora-backend.db)

;; Banco de dados em memória usando atom
;; Estrutura: {:usuario {...} :transacoes [{...} {...} ...]}
(def db (atom {:usuario {} :transacoes '()}))

;; Registra ou atualiza os dados do usuário
(defn registrar-usuario [dados]
  (swap! db assoc :usuario dados))

(defn obter-usuario []
  (:usuario @db))

;; Adiciona uma transação (alimento ou atividade) à lista
(defn registrar-transacao [transacao]
  (swap! db update :transacoes conj transacao))

;; Filtra transações por período usando filter + comparação de strings ISO (YYYY-MM-DD)
(defn- filtrar-por-periodo [transacoes data-inicio data-fim]
  (filter (fn [t]
            (and (>= (compare (:data t) data-inicio) 0)
                 (<= (compare (:data t) data-fim) 0)))
          transacoes))

;; Retorna o extrato (lista de transações) de um período
(defn extrato [data-inicio data-fim]
  (filtrar-por-periodo (:transacoes @db) data-inicio data-fim))

;; Calcula o saldo calórico de um período
;; Saldo = calorias ingeridas (alimentos) - calorias gastas (atividades)
(defn saldo [data-inicio data-fim]
  (let [transacoes (filtrar-por-periodo (:transacoes @db) data-inicio data-fim)
        alimentos  (filter #(= (:tipo %) "alimento") transacoes)
        atividades (filter #(= (:tipo %) "atividade") transacoes)
        calorias-ingeridas (reduce + 0 (map :calorias alimentos))
        calorias-gastas    (reduce + 0 (map :calorias atividades))]
    {:calorias-ingeridas calorias-ingeridas
     :calorias-gastas    calorias-gastas
     :saldo              (- calorias-ingeridas calorias-gastas)}))