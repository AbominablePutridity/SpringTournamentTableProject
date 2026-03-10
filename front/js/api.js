const API_BASE = 'http://localhost:8080/api';

class ApiService {
    constructor() {
        this.token = localStorage.getItem('token');
    }

    setToken(token) {
        this.token = token;
        if (token) {
            localStorage.setItem('token', token);
        } else {
            localStorage.removeItem('token');
        }
    }

    getToken() {
        return this.token;
    }

    async request(endpoint, options = {}) {
        const url = `${API_BASE}${endpoint}`;
        const headers = {
            'Content-Type': 'application/json',
            ...options.headers
        };

        if (this.token) {
            headers['Authorization'] = `Bearer ${this.token}`;
        }

        try {
            const response = await fetch(url, {
                ...options,
                headers
            });

            if (!response.ok) {
                const error = await response.json().catch(() => ({ error: 'Unknown error' }));
                throw new Error(error.error || `HTTP ${response.status}`);
            }

            const contentType = response.headers.get('content-type');
            if (contentType && contentType.includes('application/json')) {
                return response.json();
            }
            return response;
        } catch (error) {
            console.error('API Error:', error);
            throw error;
        }
    }

    // Auth
    login(username, password) {
        return this.request('/auth/login', {
            method: 'POST',
            body: JSON.stringify({ username, password })
        });
    }

    register(username, password, role) {
        return this.request('/auth/register', {
            method: 'POST',
            body: JSON.stringify({ username, password, role })
        });
    }

    getCurrentUser() {
        return this.request('/auth/me');
    }

    logout() {
        this.setToken(null);
    }

    // Tournaments
    getTournaments() {
        return this.request('/tournaments');
    }

    getTournament(id) {
        return this.request(`/tournaments/${id}`);
    }

    createTournament(data) {
        return this.request('/tournaments', {
            method: 'POST',
            body: JSON.stringify(data)
        });
    }

    updateTournament(id, data) {
        return this.request(`/tournaments/${id}`, {
            method: 'PUT',
            body: JSON.stringify(data)
        });
    }

    deleteTournament(id) {
        return this.request(`/tournaments/${id}`, {
            method: 'DELETE'
        });
    }

    getStandings(tournamentId) {
        return this.request(`/tournaments/${tournamentId}/standings`);
    }

    recalculateStandings(tournamentId) {
        return this.request(`/tournaments/${tournamentId}/recalculate`, {
            method: 'POST'
        });
    }

    exportPDF(tournamentId) {
        return this.request(`/tournaments/${tournamentId}/export/pdf`);
    }

    exportDOCX(tournamentId) {
        return this.request(`/tournaments/${tournamentId}/export/docx`);
    }

    // Players
    getPlayers() {
        return this.request('/players');
    }

    getPlayer(id) {
        return this.request(`/players/${id}`);
    }

    createPlayer(data) {
        return this.request('/players', {
            method: 'POST',
            body: JSON.stringify(data)
        });
    }

    updatePlayer(id, data) {
        return this.request(`/players/${id}`, {
            method: 'PUT',
            body: JSON.stringify(data)
        });
    }

    deletePlayer(id) {
        return this.request(`/players/${id}`, {
            method: 'DELETE'
        });
    }

    // Judges
    getJudges() {
        return this.request('/judges');
    }

    getJudge(id) {
        return this.request(`/judges/${id}`);
    }

    createJudge(data) {
        return this.request('/judges', {
            method: 'POST',
            body: JSON.stringify(data)
        });
    }

    updateJudge(id, data) {
        return this.request(`/judges/${id}`, {
            method: 'PUT',
            body: JSON.stringify(data)
        });
    }

    deleteJudge(id) {
        return this.request(`/judges/${id}`, {
            method: 'DELETE'
        });
    }

    // Matches
    getMatches() {
        return this.request('/matches');
    }

    getMatch(id) {
        return this.request(`/matches/${id}`);
    }

    createMatch(data) {
        return this.request('/matches', {
            method: 'POST',
            body: JSON.stringify(data)
        });
    }

    updateMatch(id, data) {
        return this.request(`/matches/${id}`, {
            method: 'PUT',
            body: JSON.stringify(data)
        });
    }

    deleteMatch(id) {
        return this.request(`/matches/${id}`, {
            method: 'DELETE'
        });
    }

    setMatchResult(id, winnerId, score) {
        return this.request(`/matches/${id}/result`, {
            method: 'PUT',
            body: JSON.stringify({ winnerId, score })
        });
    }
}

export const api = new ApiService();
export default api;
