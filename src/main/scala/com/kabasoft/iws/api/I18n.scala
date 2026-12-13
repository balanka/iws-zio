package com.kabasoft.iws.api

object I18n:
  private val dictionaries: Map[String, Map[String, String]] = Map(
    "en" -> Map(
      "id" -> "Id",
      "oid" -> "Oid",
      "modelid" -> "ModelId",
      "period" -> "Period",
      "contact" -> "Contact",
      "costcenter" -> "Cost center",
      "transdate" -> "Transdate",
      "text" -> "Text",
      "foot.text" -> "Foot text",
      "total" -> "Total",
      "posted" -> "Posted",
      "financials" -> "Financials",
      "transaction" -> "Transaction",
      "account" -> "Account",
      "account.name" -> "Acc name",
      "oaccount" -> "Cred. acc",
      "oaccount.name" -> "Cred. acc. name",
      "store" -> "Store",
      "date" -> "Transaction date",
      "copy.from" -> "Copy from",
      "article" -> "Article",
      "articleName" -> "Art.name",
      "quantity" -> "Quantity",
      "unit" -> "Unit",
      "price" -> "Price",
      "amount" -> "Amount",
      "vat" -> "VAT",
      "vat.amount" -> "VAT amt",
      "duedate" -> "Due date",
      "draft" -> "Draft",
      "columns" -> "Columns",
      "show" -> "Show",
      "rows" -> "rows",
      "prev" -> "‹ Prev",
      "next" -> "Next ›",
      "page" -> "Page",
      "of" -> "of",
      "search" -> "Search…",
      "selectAll" -> "Select all on this page"
    ),
    "de" -> Map(
      "id" -> "Nr",
      "oid" -> "O.BelegNr",
      "modelid" -> "Modelid",
      "period" -> "Periode",
      "contact" -> "Kontakt",
      "costcenter" -> "Kostenstelle",
      "transdate" -> "Belegdatum",
      "text" -> "Text",
      "foot.text" -> "Fußtext",
      "total" -> "Gesamt",
      "posted" -> "Gebucht",
      "financials" -> "Belege",
      "transaction" -> "Belege",
      "account" -> "Konto",
      "account.name" -> "Kontoname",
      "oaccount" -> "H. Konto",
      "oaccount.name" -> "H.Kto Name",
      "store" -> "Lager",
      "date" -> "Buchungsdatum",
      "copy.from" -> "Kopieren von",
      "articleName" -> "Art.Name",
      "article" -> "Artikel",
      "quantity" -> "Menge",
      "unit" -> "M.E.",
      "price" -> "Preis",
      "amount" -> "Betrag",
      "vat" -> "MwSt.",
      "vat.amount" -> "Betrag UST.",
      "duedate" -> "Fällig am",
      "draft" -> "Entwurf",
      "columns" -> "Spalte",
      "show" -> "Anzeigen",
      "rows" -> "Spalten",
      "prev" -> "‹ Vor",
      "next" -> "Zurúck ›",
      "page" -> "Seite",
      "of" -> "Von",
      "search" -> "Suchen…",
      "selectAll" -> "Alle auf diese Seite markieren"
    ),
    "fr" -> Map(
      "id" -> "Nº",
      "oid" -> "Référence",
      "modelid" -> "Modelid",
      "period" -> "Période",
      "contact" -> "Contacte",
      "costcenter" -> "Centre coût",
      "transdate" -> "Date d. valeur",
      "text" -> "Texte",
      "foot.text" -> "Bas de page",
      "total" -> "Totale",
      "posted" -> "Validé",
      "financials" -> "Journals",
      "transaction" -> "Journals",
      "account" -> "Compte",
      "account.name" -> "Nom compte",
      "oaccount" -> "Cpte.crédit",
      "oaccount.name" -> "Name Cpte.crédit",
      "store" -> "Magasin",
      "date" -> "Date piece",
      "copy.from" -> "Copier de",
      "article" -> "Article",
      "articleName" -> "Libélé",
      "quantity" -> "Quantité",
      "unit" -> "Unité",
      "price" -> "Prix",
      "amount" -> "Montant",
      "vat" -> "Tva",
      "vat.amount" -> "Montant Tva",
      "duedate" -> "Echéance",
      "draft" -> "Brouillon",
      "columns" -> "Colonnes",
      "show" -> "Afficher",
      "rows" -> "Enregistrements",
      "prev" -> "‹ Précédent",
      "next" -> "Suivant ›",
      "page" -> "Page",
      "of" -> "de",
      "search" -> "Chercher…",
      "selectAll" -> "Selectioner tous en. sur la page "
    )
  )

  // Reverted to ThreadLocal to avoid ZIO FiberRef compile errors
  private val currentDictionary = new ThreadLocal[Map[String, String]]:
    override def initialValue(): Map[String, String] = dictionaries("en")

  def setLocale(lang: String): Unit =
    currentDictionary.set(dictionaries.getOrElse(lang, dictionaries("en")))

  def clear(): Unit =
    currentDictionary.remove()

  def t(key: String): String =
    currentDictionary.get().getOrElse(key, key)

  /**
   * Wraps synchronous rendering to guarantee the correct language is used,
   * even if ZIO shifted the execution to a different thread.
   */
  def withLocale[A](lang: String)(block: => A): A =
    val old = currentDictionary.get()
    setLocale(lang)
    try block
    finally currentDictionary.set(old)