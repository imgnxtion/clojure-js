(ns clojurejs.cli
  (:require [clojure.data.json :as json]
            [clojurejs.core :as core]
            [clojurejs.transform :as xform])
  (:gen-class))

(defn- slurp-stdin []
  (let [sb (StringBuilder.)]
    (loop [c (.read *in*)]
      (if (neg? c)
        (str sb)
        (do (.append sb (char c))
            (recur (.read *in*)))))))

(defn -main [& args]
  (let [argsv (vec args)
        file-idx (.indexOf argsv "--file")
        rename-idx (.indexOf argsv "--rename")
        src (cond
              (and (>= file-idx 0) (< (inc file-idx) (count argsv)))
              (slurp (nth argsv (inc file-idx)))
              :else (slurp-stdin))
        ast (core/parse src)
        ast' (if (>= rename-idx 0)
               (let [a (nth argsv (inc rename-idx))
                     b (nth argsv (+ 2 rename-idx))]
                 (xform/rename-ident ast a b))
               ast)]
    (println (json/write-str ast' :escape-unicode false :indent true))))
