'use strict';

/**
 * Verifie que tous les champs marques "required" d'un formulaire sont
 * remplis. Complete (sans remplacer) la validation HTML5 native et la
 * validation cote serveur : 3 niveaux, norme courante pour les
 * formulaires web.
 */
function validerFormulaire(form) {
    var champsVides = [];
    var premierChampInvalide = null;
    var elements = form.querySelectorAll('[required]');

    for (var i = 0; i < elements.length; i++) {
        var champ = elements[i];
        if (!champ.value || champ.value.trim() === '') {
            var label = form.querySelector('label[for="' + champ.id + '"]');
            champsVides.push(label ? label.textContent.replace('*', '').trim() : champ.name);
            if (!premierChampInvalide) {
                premierChampInvalide = champ;
            }
        }
    }

    if (champsVides.length > 0) {
        alert('Veuillez completer le(s) champ(s) obligatoire(s) suivant(s) :\n- ' + champsVides.join('\n- '));
        if (premierChampInvalide) {
            premierChampInvalide.focus();
        }
        return false;
    }
    return true;
}

/**
 * Formulaire "Occupation" uniquement : l'heure de fin doit etre apres
 * l'heure de debut. Double le controle deja fait cote serveur
 * (OccuperServlet.validerParametres), pour un retour immediat.
 */
function validerHoraires(form) {
    var champDebut = form.querySelector('[name="heureDebut"]');
    var champFin = form.querySelector('[name="heureFin"]');
    if (!champDebut || !champFin) {
        return true;
    }

    var debut = champDebut.value;
    var fin = champFin.value;
    if (debut && fin && fin <= debut) {
        alert("L'heure de fin doit etre apres l'heure de debut.");
        champFin.focus();
        return false;
    }
    return true;
}

/* ====================================================================
   MODALE DE CONFIRMATION DE SUPPRESSION (remplace window.confirm())
   --------------------------------------------------------------------
   - S'affiche avec un style coherent avec le reste de l'application.
   - Plus de bandeau "localhost:8081 indique" du navigateur.
   - Signature : confirmerSuppression(event, libelle)
       * event  : objet Event du clic (obligatoire pour recuperer le lien)
       * libelle : texte descriptif de l'element a supprimer
   ==================================================================== */

/** Reference vers la modale courante (pour la fermer proprement). */
var _modalCourante = null;

/**
 * Instancie un bouton <button>/<a> avec la classe CSS demandee.
 * (Factorisation pour eviter la repetition dans creerModale.)
 */
function _creerBoutonModal(texte, classeCss, estSecondaire) {
    var btn = document.createElement('button');
    btn.type = 'button';
    btn.className = 'btn ' + classeCss;
    btn.textContent = texte;
    return btn;
}

/**
 * Cree et injecte dans le DOM une modale de confirmation.
 * Retourne un objet { overlay, boutonAnnuler, boutonConfirmer }.
 */
function _creerModale(titre, message, libelleElement) {
    // ----- Overlay (fond sombre clique = annuler) -----
    var overlay = document.createElement('div');
    overlay.className = 'modal-overlay';
    overlay.setAttribute('role', 'dialog');
    overlay.setAttribute('aria-modal', 'true');
    overlay.setAttribute('aria-labelledby', 'modal-titre');
    overlay.tabIndex = -1;

    // ----- Carte modale -----
    var modal = document.createElement('div');
    modal.className = 'modal';

    // -- Header --
    var header = document.createElement('div');
    header.className = 'modal-header';
    var titreEl = document.createElement('h3');
    titreEl.className = 'modal-title';
    titreEl.id = 'modal-titre';
    titreEl.textContent = titre;
    header.appendChild(titreEl);

    // -- Body --
    var body = document.createElement('div');
    body.className = 'modal-body';
    var texte = document.createElement('span');
    texte.textContent = message;
    body.appendChild(texte);
    if (libelleElement) {
        var strong = document.createElement('strong');
        strong.textContent = libelleElement;
        body.appendChild(document.createElement('br'));
        body.appendChild(strong);
    }

    // -- Footer (boutons) --
    var footer = document.createElement('div');
    footer.className = 'modal-footer';
    var btnAnnuler = _creerBoutonModal('Annuler', 'btn-secondary');
    var btnConfirmer = _creerBoutonModal('Supprimer', 'btn-danger');
    btnConfirmer.setAttribute('aria-label', 'Confirmer la suppression');

    footer.appendChild(btnAnnuler);
    footer.appendChild(btnConfirmer);

    // Assemblage final
    modal.appendChild(header);
    modal.appendChild(body);
    modal.appendChild(footer);
    overlay.appendChild(modal);
    document.body.appendChild(overlay);

    // Focus accesible : on positionne le focus sur "Annuler" par defaut
    // (recommandation WCAG : action la moins dangereuse en premier).
    setTimeout(function () { btnAnnuler.focus(); }, 0);

    return {
        overlay: overlay,
        boutonAnnuler: btnAnnuler,
        boutonConfirmer: btnConfirmer,
        elementARevenir: document.activeElement
    };
}

/**
 * Detruit proprement la modale courante et restitue le focus a
 * l'element qui l'avait ouvert (accessibilite clavier).
 */
function _fermerModale() {
    if (!_modalCourante) return;
    var ancienFocus = _modalCourante.elementARevenir;
    document.body.removeChild(_modalCourante.overlay);
    _modalCourante = null;
    // Suppression des ecouteurs globaux attaches par confirmerSuppression
    document.removeEventListener('keydown', _gererToucheModale);
    if (ancienFocus && typeof ancienFocus.focus === 'function') {
        ancienFocus.focus();
    }
}

/** Gestion clavier (Echap = fermer, Entree = confirmer). */
function _gererToucheModale(ev) {
    if (!_modalCourante) return;
    if (ev.key === 'Escape') {
        ev.preventDefault();
        _fermerModale();
    } else if (ev.key === 'Enter') {
        // Espace/Entree sur le bouton confirmer : declenche la suppression
        if (ev.target === _modalCourante.boutonConfirmer ||
            ev.target === _modalCourante.overlay ||
            ev.target.classList.contains('modal')) {
            ev.preventDefault();
            _modalCourante.boutonConfirmer.click();
        }
    }
}

/**
 * Affiche une modale de confirmation personnalisee.
 *
 * @param {Event} event - Evenement du clic sur le lien de suppression.
 * @param {string} libelle - Description (ex: "le professeur Rakoto Jean").
 * @returns {boolean} false (systematiquement : la redirection est faite
 *                   plus tard via l'URL stockee si l'utilisateur confirme).
 */
function confirmerSuppression(event, libelle) {
    // --- 1. Bloquer immediatement le suivi du lien ---
    if (event) {
        event.preventDefault();
        event.stopPropagation();
    }

    // Recuperer l'URL de suppression depuis le lien (<a href="..."> clic)
    var lien = event ? (event.currentTarget || event.target) : null;
    var urlSuppression = lien && lien.getAttribute ? lien.getAttribute('href') : null;
    // Fallback si href introuvable : ne rien faire (securite)
    if (!urlSuppression) {
        return false;
    }

    // --- 2. Si une modale est deja ouverte, la fermer d'abord ---
    if (_modalCourante) {
        _fermerModale();
    }

    // --- 3. Construire la modale ---
    _modalCourante = _creerModale(
        'Confirmer la suppression',
        'Voulez-vous vraiment supprimer cet element ?',
        libelle
    );

    // --- 4. Ajouter l'avertissement "irreversible" dans le body ---
    var avertissement = document.createElement('p');
    avertissement.style.marginTop = '0.8rem';
    avertissement.style.fontSize = '0.85rem';
    avertissement.style.color = '#7f8c8d';
    avertissement.style.fontStyle = 'italic';
    avertissement.textContent = "Cette action est irreversible.";
    _modalCourante.overlay.querySelector('.modal-body').appendChild(avertissement);

    // --- 5. Ecouteurs des boutons ---
    _modalCourante.boutonAnnuler.addEventListener('click', function () {
        _fermerModale();
    });

    _modalCourante.boutonConfirmer.addEventListener('click', function () {
        // Indicateur visuel pendant la navigation (feedback immediate)
        this.disabled = true;
        this.textContent = 'Suppression...';
        // Rediriger apres un tout petit delai (laisser le temps au
        // navigateur de dessiner l'etat "disabled" avant le changement
        // de page)
        setTimeout(function () {
            window.location.href = urlSuppression;
        }, 80);
    });

    // Clic hors de la modale (sur l'overlay) = annuler
    _modalCourante.overlay.addEventListener('click', function (ev) {
        if (ev.target === _modalCourante.overlay) {
            _fermerModale();
        }
    });

    // Bloquer la propagation du clic a l'interieur de la carte
    // (sinon, l'overlay capte le clic et ferme la modale a tout coup)
    var carte = _modalCourante.overlay.querySelector('.modal');
    carte.addEventListener('click', function (ev) { ev.stopPropagation(); });

    // Gestion clavier globale (Echap / Entree)
    document.addEventListener('keydown', _gererToucheModale);

    return false;
}

/**
 * A chainer en DERNIER dans onsubmit, apres les validations : empeche
 * le double-clic sur "Enregistrer" pendant que la page navigue, ce qui
 * eviterait sinon un doublon en base.
 */
function desactiverSoumission(form) {
    var bouton = form.querySelector('button[type="submit"]');
    if (bouton) {
        bouton.disabled = true;
        bouton.textContent = 'Enregistrement...';
    }
    return true;
}
