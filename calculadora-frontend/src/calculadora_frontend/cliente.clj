(ns calculadora-frontend.cliente
  (:require [clj-http.client :as http]
            [cheshire.core :as json]
            [calculadora-frontend.config :as config]))

(defn- post! [endpoint body]
  (http/post (str config/base-url endpoint)
             {:body         (json/generate-string body)
              :content-type :json
              :as           :json}))

(defn- get! [endpoint]
  (http/get (str config/base-url endpoint)
            {:as :json}))

(defn registrar-usuario [nome altura peso idade sexo]
  (let [res (post! "/usuario" {:nome nome :altura altura :peso peso :idade idade :sexo sexo})]
    (get-in res [:body :mensagem])))

(defn obter-usuario []
  (:body (get! "/usuario")))

(defn registrar-alimento [descricao quantidade data]
  (let [res (post! "/alimentos" {:descricao descricao :quantidade quantidade :data data})]
    (get-in res [:body :transacao])))

(defn registrar-atividade [descricao duracao data]
  (let [res (post! "/atividades" {:descricao descricao :duracao duracao :data data})]
    (get-in res [:body :transacao])))

(defn obter-extrato [data-inicio data-fim]
  (let [res (get! (str "/extrato/" data-inicio "/" data-fim))]
    (get-in res [:body :transacoes])))

(defn obter-saldo [data-inicio data-fim]
  (let [res (get! (str "/saldo/" data-inicio "/" data-fim))]
    (:body res)))