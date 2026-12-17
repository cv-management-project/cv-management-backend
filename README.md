# cv-management-project
Backend REST API for CV Management application using Spring Boot

## Limites connues

- Doublons d'activités : le service refuse une activité si la même personne possède déjà une activité
  avec la même année, la même nature et le même titre, sans tenir compte des majuscules (réponse 409).
  La base de données garantit aussi cette règle grâce à la contrainte unique
  `uk_activity_person_year_nature_title`, y compris en cas de requêtes simultanées.
  Cette contrainte tient compte des majuscules : deux créations **simultanées** dont les titres ne diffèrent
  que par la casse (par exemple « Java » et « java ») peuvent toutes les deux être enregistrées.
  Ce cas est jugé très improbable (un seul utilisateur modifie son propre CV) et a été accepté.
