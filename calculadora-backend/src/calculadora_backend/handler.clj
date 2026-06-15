(ns calculadora-backend.handler
  (:require [compojure.core :refer :all]
            [compojure.route :as route]
            [ring.middleware.json :refer [wrap-json-body wrap-json-response]]
            [ring.middleware.params :refer [wrap-params]]   ;; <- adicionar
            [ring.util.response :refer [response]]
            [calculadora-backend.db :as db]
            [calculadora-backend.api :as api]))

;; ── Endpoints ──────────────────────────────────────────────────────────────────

;; POST /usuario
;; Body: {"nome": "José", "altura": 1.75, "peso": 75, "idade": 25, "sexo": "M"}
(defn registrar-usuario [req]
  (let [dados (:body req)]
    (db/registrar-usuario dados)
    (response {:mensagem "Usuário registrado com sucesso"
               :usuario  dados})))

;; GET /usuario
(defn get-usuario [_]
  (let [usuario (db/obter-usuario)]
    (if (empty? usuario)
      (response {:mensagem "Nenhum usuário cadastrado."})
      (response usuario))))

;; POST /alimentos
;; Body: {"descricao": "rice", "quantidade": 200, "data": "2024-06-01"}
(defn registrar-alimento [req]
  (let [body         (:body req)
        descricao    (:descricao body)
        quantidade   (or (:quantidade body) 100)        ;; padrão 100g
        calorias-api (api/buscar-calorias-alimento descricao)
        ;; USDA retorna calorias por porção — ajusta pela quantidade informada
        calorias     (if calorias-api
                       (int (* calorias-api (/ quantidade 100.0)))
                       (or (:calorias body) 0))
        transacao    {:tipo       "alimento"
                      :descricao  descricao
                      :quantidade quantidade
                      :calorias   calorias
                      :data       (:data body)}]
    (db/registrar-transacao transacao)
    (response {:mensagem  "Alimento registrado com sucesso"
               :transacao transacao})))

;; POST /atividades
;; Body: {"descricao": "running", "duracao": 30, "data": "2024-06-01"}
(defn registrar-atividade [req]
  (let [body         (:body req)
        descricao    (:descricao body)
        duracao      (or (:duracao body) 60)            ;; padrão 60 minutos
        calorias-api (api/buscar-calorias-atividade descricao)
        ;; API Ninjas retorna calorias por hora — ajusta pela duração informada
        calorias     (if calorias-api
                       (int (* calorias-api (/ duracao 60.0)))
                       (or (:calorias body) 0))
        transacao    {:tipo      "atividade"
                      :descricao descricao
                      :duracao   duracao
                      :calorias  calorias
                      :data      (:data body)}]
    (db/registrar-transacao transacao)
    (response {:mensagem  "Atividade registrada com sucesso"
               :transacao transacao})))


;; GET /extrato/2024-06-01/2024-06-30
(defn get-extrato [data-inicio data-fim]
  (let [transacoes (db/extrato data-inicio data-fim)]
    (response {:transacoes transacoes})))

;; GET /saldo/2024-06-01/2024-06-30
(defn get-saldo [data-inicio data-fim]
  (response (db/saldo data-inicio data-fim)))

;; ── Rotas ──────────────────────────────────────────────────────────────────────

(defroutes app-routes
  (GET "/"          []  (response {:mensagem "Bem-vindo à Calculadora de Calorias - Backend!"}))
  (POST "/usuario"    req (registrar-usuario req))
  (GET  "/usuario"    req (get-usuario req))
  (POST "/alimentos"  req (registrar-alimento req))
  (POST "/atividades" req (registrar-atividade req))
  (GET  "/extrato/:data-inicio/:data-fim" [data-inicio data-fim] (get-extrato data-inicio data-fim))
  (GET  "/saldo/:data-inicio/:data-fim" [data-inicio data-fim] (get-saldo data-inicio data-fim))
  (route/not-found {:mensagem "Rota não encontrada"}))

(def app
  (-> app-routes
      (wrap-json-body {:keywords? true})           ; lê o body como mapa Clojure com keywords
      wrap-json-response                     ; serializa a resposta para JSON automaticamente
      wrap-params))