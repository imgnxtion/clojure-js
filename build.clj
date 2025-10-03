(ns build
  (:require [clojure.tools.build.api :as b]))

(def lib 'clojurejs/clojurejs)
(def class-dir "target/classes")
(def basis (b/create-basis {:project "deps.edn"}))
(def uber-file "target/ClojureJS-standalone.jar")
(def main 'clojurejs.cli)

(defn clean [_]
  (b/delete {:path "target"})
  (println "cleaned target/"))

(defn uber [_]
  (clean nil)
  (b/copy-dir {:src-dirs ["src"] :target-dir class-dir})
  (b/compile-clj {:basis basis :src-dirs ["src"] :class-dir class-dir})
  (b/uber {:class-dir class-dir
           :uber-file uber-file
           :basis basis
           :main main})
  (println "built" uber-file))

(defn native [_]
  (when-not (.exists (java.io.File. uber-file))
    (uber nil))
  (let [cmd ["native-image"
             "--no-fallback"
             "--install-exit-handlers"
             "--initialize-at-build-time"
             "--report-unsupported-elements-at-runtime"
             "-H:Name=clojurejs"
             "-H:+AddAllCharsets"
             "-jar" uber-file]]
    (println "Running:" (clojure.string/join " " cmd))
    (let [{:keys [exit]} (b/process {:proc cmd})]
      (when-not (zero? exit)
        (throw (ex-info "native-image failed" {:exit exit}))))
    (println "built ./clojurejs")))

(defn all [_]
  (uber nil)
  (native nil))
