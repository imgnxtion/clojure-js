(ns clojurejs.core
  (:require [instaparse.core :as ip]))

(def grammar
  "program = (stmt <';'>)* <ws*>
   stmt    = vardecl | assign | expr
   vardecl = <'let'> ws ident ws <'='> ws expr
   assign  = ident ws <'='> ws expr
   expr    = number | ident
   ident   = #'[A-Za-z_][A-Za-z0-9_]*'
   number  = #'[0-9]+(\\.[0-9]+)?'
   ws      = #'\\s+'")

(def parser (ip/parser grammar))

(defn- token->str [xs]
  (cond
    (string? xs) xs
    (sequential? xs) (apply str xs)
    :else (str xs)))

(defn- to-ast [t]
  (if (string? t) t
      (let [[tag & xs] t]
        (case tag
          :program {:type :program
                    :body (->> xs (map to-ast) (remove nil?) vec)}
          :vardecl (let [[_ _ id _ _ _ ex] t]
                     {:type :var
                      :name (-> id to-ast :name)
                      :init (to-ast ex)})
          :assign  (let [[id _ _ _ ex] xs]
                     {:type :assign
                      :name (-> id to-ast :name)
                      :value (to-ast ex)})
          :expr    (to-ast (first xs))
          :ident   {:type :ident :name (token->str xs)}
          :number  {:type :number :value (Double/parseDouble (token->str xs))}
          (->> xs (map to-ast) (remove nil?)))))))

(defn parse [src]
  (let [tree (parser src)]
    (if (ip/failure? tree)
      (throw (ex-info "Parse error" {:failure tree}))
      (to-ast tree))))
