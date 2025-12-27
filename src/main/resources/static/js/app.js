// app.js - Gestion Devis & Factures

const API_BASE_URL = 'http://localhost:8080/api';

// Fonctions utilitaires
const API = {
    async get(endpoint) {
        const response = await fetch(`${API_BASE_URL}${endpoint}`);
        return response.json();
    },

    async post(endpoint, data) {
        const response = await fetch(`${API_BASE_URL}${endpoint}`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(data)
        });
        return response.json();
    },

    async put(endpoint, data) {
        const response = await fetch(`${API_BASE_URL}${endpoint}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(data)
        });
        return response.json();
    },

    async delete(endpoint) {
        const response = await fetch(`${API_BASE_URL}${endpoint}`, {
            method: 'DELETE'
        });
        return response;
    }
};

// Gestion des messages
const Message = {
    show(type, message) {
        const alertDiv = document.createElement('div');
        alertDiv.className = `alert alert-${type}`;
        alertDiv.textContent = message;

        const container = document.querySelector('.container') || document.body;
        container.insertBefore(alertDiv, container.firstChild);

        setTimeout(() => {
            alertDiv.remove();
        }, 5000);
    },

    success(message) {
        this.show('success', message);
    },

    error(message) {
        this.show('danger', message);
    },

    info(message) {
        this.show('info', message);
    }
};

// Gestion des clients
class ClientManager {
    async loadClients() {
        try {
            const clients = await API.get('/clients');
            this.renderClients(clients);
        } catch (error) {
            Message.error('Erreur lors du chargement des clients');
        }
    }

    renderClients(clients) {
        const tbody = document.querySelector('#clientsTable tbody');
        if (!tbody) return;

        tbody.innerHTML = '';
        clients.forEach(client => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${client.id}</td>
                <td>${client.nom}</td>
                <td>${client.email}</td>
                <td>${client.telephone || ''}</td>
                <td>
                    <button class="btn btn-sm btn-primary" onclick="clientManager.editClient(${client.id})">
                        Modifier
                    </button>
                    <button class="btn btn-sm btn-danger" onclick="clientManager.deleteClient(${client.id})">
                        Supprimer
                    </button>
                </td>
            `;
            tbody.appendChild(row);
        });
    }

    async createClient() {
        const form = document.getElementById('clientForm');
        if (!form) return;

        const clientData = {
            nom: form.querySelector('#nom').value,
            email: form.querySelector('#email').value,
            telephone: form.querySelector('#telephone').value,
            adresse: form.querySelector('#adresse').value
        };

        try {
            await API.post('/clients', clientData);
            Message.success('Client créé avec succès');
            form.reset();
            this.loadClients();
        } catch (error) {
            Message.error('Erreur lors de la création du client');
        }
    }

    async editClient(id) {
        try {
            const client = await API.get(`/clients/${id}`);
            this.showEditForm(client);
        } catch (error) {
            Message.error('Erreur lors du chargement du client');
        }
    }

    showEditForm(client) {
        // À implémenter selon votre interface
        console.log('Édition du client:', client);
    }

    async deleteClient(id) {
        if (confirm('Voulez-vous vraiment supprimer ce client ?')) {
            try {
                await API.delete(`/clients/${id}`);
                Message.success('Client supprimé avec succès');
                this.loadClients();
            } catch (error) {
                Message.error('Erreur lors de la suppression');
            }
        }
    }
}

// Gestion des produits
class ProductManager {
    async loadProducts() {
        try {
            const products = await API.get('/produits');
            this.renderProducts(products);
        } catch (error) {
            Message.error('Erreur lors du chargement des produits');
        }
    }

    renderProducts(products) {
        const tbody = document.querySelector('#productsTable tbody');
        if (!tbody) return;

        tbody.innerHTML = '';
        products.forEach(product => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${product.id}</td>
                <td>${product.nom}</td>
                <td>${product.prixUnitaire} MAD</td>
                <td>${product.stock}</td>
                <td>${product.categorie || ''}</td>
                <td>
                    <button class="btn btn-sm btn-primary" onclick="productManager.editProduct(${product.id})">
                        Modifier
                    </button>
                    <button class="btn btn-sm btn-danger" onclick="productManager.deleteProduct(${product.id})">
                        Supprimer
                    </button>
                </td>
            `;
            tbody.appendChild(row);
        });
    }

    async createProduct() {
        const form = document.getElementById('productForm');
        if (!form) return;

        const productData = {
            nom: form.querySelector('#nom').value,
            description: form.querySelector('#description').value,
            prixUnitaire: parseFloat(form.querySelector('#prix').value),
            stock: parseInt(form.querySelector('#stock').value),
            categorie: form.querySelector('#categorie').value
        };

        try {
            await API.post('/produits', productData);
            Message.success('Produit créé avec succès');
            form.reset();
            this.loadProducts();
        } catch (error) {
            Message.error('Erreur lors de la création du produit');
        }
    }

    async deleteProduct(id) {
        if (confirm('Voulez-vous vraiment supprimer ce produit ?')) {
            try {
                await API.delete(`/produits/${id}`);
                Message.success('Produit supprimé avec succès');
                this.loadProducts();
            } catch (error) {
                Message.error('Erreur lors de la suppression');
            }
        }
    }
}

// Gestion des devis
class DevisManager {
    async loadDevis() {
        try {
            const devis = await API.get('/devis');
            this.renderDevis(devis);
        } catch (error) {
            Message.error('Erreur lors du chargement des devis');
        }
    }

    renderDevis(devis) {
        const tbody = document.querySelector('#devisTable tbody');
        if (!tbody) return;

        tbody.innerHTML = '';
        devis.forEach(devis => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${devis.numeroDevis}</td>
                <td>${devis.client?.nom || 'N/A'}</td>
                <td>${devis.dateCreation}</td>
                <td>${devis.totalTTC} MAD</td>
                <td><span class="badge badge-${this.getStatusClass(devis.statut)}">${devis.statut}</span></td>
                <td>
                    <button class="btn btn-sm btn-primary" onclick="devisManager.viewDevis(${devis.id})">
                        Voir
                    </button>
                    <button class="btn btn-sm btn-success" onclick="devisManager.generateFacture(${devis.id})">
                        Facturer
                    </button>
                </td>
            `;
            tbody.appendChild(row);
        });
    }

    getStatusClass(statut) {
        switch(statut) {
            case 'VALIDE': return 'success';
            case 'BROUILLON': return 'warning';
            case 'REFUSE': return 'danger';
            default: return 'info';
        }
    }

    async generateFacture(devisId) {
        if (confirm('Créer une facture à partir de ce devis ?')) {
            try {
                const facture = await API.post(`/factures/devis/${devisId}`);
                Message.success('Facture créée avec succès');
                window.location.href = `/factures.html?id=${facture.id}`;
            } catch (error) {
                Message.error('Erreur lors de la création de la facture');
            }
        }
    }
}

// Gestion des factures
class FactureManager {
    async loadFactures() {
        try {
            const factures = await API.get('/factures');
            this.renderFactures(factures);
        } catch (error) {
            Message.error('Erreur lors du chargement des factures');
        }
    }

    renderFactures(factures) {
        const tbody = document.querySelector('#facturesTable tbody');
        if (!tbody) return;

        tbody.innerHTML = '';
        factures.forEach(facture => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${facture.numeroFacture}</td>
                <td>${facture.client?.nom || 'N/A'}</td>
                <td>${facture.dateEmission}</td>
                <td>${facture.montantTTC} MAD</td>
                <td><span class="badge badge-${this.getStatusClass(facture.statut)}">${facture.statut}</span></td>
                <td>
                    <button class="btn btn-sm btn-primary" onclick="factureManager.viewFacture(${facture.id})">
                        Voir
                    </button>
                    <button class="btn btn-sm btn-success" onclick="factureManager.downloadPDF(${facture.id})">
                        PDF
                    </button>
                </td>
            `;
            tbody.appendChild(row);
        });
    }

    getStatusClass(statut) {
        switch(statut) {
            case 'PAYEE': return 'success';
            case 'EN_ATTENTE': return 'warning';
            case 'ANNULEE': return 'danger';
            default: return 'info';
        }
    }

    async downloadPDF(factureId) {
        try {
            const response = await fetch(`${API_BASE_URL}/pdf/facture/${factureId}`);
            const blob = await response.blob();
            const url = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = `facture-${factureId}.pdf`;
            document.body.appendChild(a);
            a.click();
            document.body.removeChild(a);
            window.URL.revokeObjectURL(url);
        } catch (error) {
            Message.error('Erreur lors du téléchargement du PDF');
        }
    }
}

// Gestion du dashboard
class Dashboard {
    async loadStats() {
        try {
            const stats = await API.get('/statistiques/dashboard');
            this.renderStats(stats);
        } catch (error) {
            Message.error('Erreur lors du chargement des statistiques');
        }
    }

    renderStats(stats) {
        document.getElementById('totalClients').textContent = stats.total_clients;
        document.getElementById('facturesEnAttente').textContent = stats.factures_en_attente;
        document.getElementById('chiffreAffaires').textContent = stats.chiffre_affaires + ' MAD';
        document.getElementById('facturesImpayees').textContent = stats.factures_impayees_count;
    }
}

// Initialisation des managers
const clientManager = new ClientManager();
const productManager = new ProductManager();
const devisManager = new DevisManager();
const factureManager = new FactureManager();
const dashboard = new Dashboard();

// Initialisation de l'application
document.addEventListener('DOMContentLoaded', function() {
    // Charger les données en fonction de la page
    if (document.getElementById('clientsTable')) {
        clientManager.loadClients();
    }

    if (document.getElementById('productsTable')) {
        productManager.loadProducts();
    }

    if (document.getElementById('devisTable')) {
        devisManager.loadDevis();
    }

    if (document.getElementById('facturesTable')) {
        factureManager.loadFactures();
    }

    if (document.getElementById('dashboardStats')) {
        dashboard.loadStats();
    }

    // Gérer les formulaires
    const clientForm = document.getElementById('clientForm');
    if (clientForm) {
        clientForm.addEventListener('submit', function(e) {
            e.preventDefault();
            clientManager.createClient();
        });
    }

    const productForm = document.getElementById('productForm');
    if (productForm) {
        productForm.addEventListener('submit', function(e) {
            e.preventDefault();
            productManager.createProduct();
        });
    }
});

// Fonctions globales pour les boutons HTML
window.clientManager = clientManager;
window.productManager = productManager;
window.devisManager = devisManager;
window.factureManager = factureManager;