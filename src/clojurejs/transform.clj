(ns clojurejs.transform
  (:require [clojure.walk :as walk]))

(defn rename-ident [ast from to]
  (walk/postwalk
    (fn [n]
      (if (and (map? n) (= (:type n) :ident) (= (:name n) from))
        (assoc n :name to)
        n))
    ast))
