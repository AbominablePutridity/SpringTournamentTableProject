import { api } from './api.js';

class App {
    constructor() {
        this.currentUser = null;
        this.currentView = 'tournaments';
        this.currentTournamentId = null;
        this.editingId = null;
        this.init();
    }

    init() {
        this.setupEventListeners();
        this.checkAuth();
    }

    setupEventListeners() {
        // Auth tabs
        document.querySelectorAll('.auth-tab').forEach(tab => {
            tab.addEventListener('click', (e) => this.switchAuthTab(e.target.dataset.tab));
        });

        // Auth forms
        document.getElementById('login-form').addEventListener('submit', (e) => this.handleLogin(e));
        document.getElementById('register-form').addEventListener('submit', (e) => this.handleRegister(e));
        document.getElementById('logout-btn').addEventListener('click', () => this.logout());

        // Navigation
        document.querySelectorAll('.nav-item').forEach(item => {
            item.addEventListener('click', (e) => {
                e.preventDefault();
                this.navigate(e.target.closest('.nav-item').dataset.view);
            });
        });

        // Tournament form
        document.getElementById('add-tournament-btn').addEventListener('click', () => this.showTournamentForm());
        document.getElementById('cancel-tournament').addEventListener('click', () => this.hideTournamentForm());
        document.getElementById('tournament-form').addEventListener('submit', (e) => this.handleTournamentSubmit(e));

        // Player form
        document.getElementById('add-player-btn').addEventListener('click', () => this.showPlayerForm());
        document.getElementById('cancel-player').addEventListener('click', () => this.hidePlayerForm());
        document.getElementById('player-form').addEventListener('submit', (e) => this.handlePlayerSubmit(e));

        // Judge form
        document.getElementById('add-judge-btn').addEventListener('click', () => this.showJudgeForm());
        document.getElementById('cancel-judge').addEventListener('click', () => this.hideJudgeForm());
        document.getElementById('judge-form').addEventListener('submit', (e) => this.handleJudgeSubmit(e));

        // Match form
        document.getElementById('add-match-btn').addEventListener('click', () => this.showMatchForm());
        document.getElementById('cancel-match').addEventListener('click', () => this.hideMatchForm());
        document.getElementById('match-form').addEventListener('submit', (e) => this.handleMatchSubmit(e));
    }

    checkAuth() {
        const token = api.getToken();
        if (token) {
            this.showMainView();
            this.loadAllData();
        } else {
            this.showAuthView();
        }
    }

    showAuthView() {
        document.getElementById('auth-view').classList.remove('hidden');
        document.getElementById('main-view').classList.add('hidden');
    }

    showMainView() {
        document.getElementById('auth-view').classList.add('hidden');
        document.getElementById('main-view').classList.remove('hidden');
    }

    switchAuthTab(tab) {
        document.querySelectorAll('.auth-tab').forEach(t => t.classList.remove('active'));
        document.querySelector(`[data-tab="${tab}"]`).classList.add('active');

        if (tab === 'login') {
            document.getElementById('login-form').classList.remove('hidden');
            document.getElementById('register-form').classList.add('hidden');
        } else {
            document.getElementById('login-form').classList.add('hidden');
            document.getElementById('register-form').classList.remove('hidden');
        }
    }

    async handleLogin(e) {
        e.preventDefault();
        const username = document.getElementById('login-username').value;
        const password = document.getElementById('login-password').value;

        try {
            const response = await api.login(username, password);
            api.setToken(response.token);
            localStorage.setItem('username', response.username);
            localStorage.setItem('role', response.role);
            this.showMainView();
            this.loadAllData();
            this.showToast('Добро пожаловать!', 'success');
        } catch (error) {
            this.showAuthError(error.message);
        }
    }

    async handleRegister(e) {
        e.preventDefault();
        const username = document.getElementById('register-username').value;
        const password = document.getElementById('register-password').value;
        const role = document.getElementById('register-role').value;

        try {
            const response = await api.register(username, password, role);
            api.setToken(response.token);
            localStorage.setItem('username', response.username);
            localStorage.setItem('role', response.role);
            this.showMainView();
            this.loadAllData();
            this.showToast('Регистрация успешна!', 'success');
        } catch (error) {
            this.showAuthError(error.message);
        }
    }

    showAuthError(message) {
        const errorEl = document.getElementById('auth-error');
        errorEl.textContent = message;
        errorEl.classList.remove('hidden');
        setTimeout(() => errorEl.classList.add('hidden'), 5000);
    }

    logout() {
        api.logout();
        localStorage.removeItem('username');
        localStorage.removeItem('role');
        this.showAuthView();
    }

    navigate(view) {
        this.currentView = view;
        document.querySelectorAll('.nav-item').forEach(item => {
            item.classList.toggle('active', item.dataset.view === view);
        });
        document.querySelectorAll('.view-section').forEach(section => {
            section.classList.toggle('active', section.id === `${view}-view`);
        });

        // Hide all forms and standings
        this.hideAllForms();
        document.getElementById('standings-container').classList.add('hidden');
    }

    hideAllForms() {
        document.getElementById('tournament-form-container').classList.add('hidden');
        document.getElementById('player-form-container').classList.add('hidden');
        document.getElementById('judge-form-container').classList.add('hidden');
        document.getElementById('match-form-container').classList.add('hidden');
    }

    async loadAllData() {
        document.getElementById('current-user').textContent = localStorage.getItem('username');
        document.getElementById('current-role').textContent = localStorage.getItem('role');

        try {
            await Promise.all([
                this.loadTournaments(),
                this.loadPlayers(),
                this.loadJudges(),
                this.loadMatches()
            ]);
        } catch (error) {
            this.showToast('Ошибка загрузки данных', 'error');
        }
    }

    showToast(message, type = 'success') {
        const toast = document.createElement('div');
        toast.className = `toast toast-${type}`;
        toast.textContent = message;
        document.body.appendChild(toast);
        setTimeout(() => toast.remove(), 3000);
    }

    // ==================== TOURNAMENTS ====================
    async loadTournaments() {
        try {
            const tournaments = await api.getTournaments();
            this.renderTournaments(tournaments);
        } catch (error) {
            console.error('Error loading tournaments:', error);
        }
    }

    renderTournaments(tournaments) {
        const container = document.getElementById('tournaments-list');
        
        if (tournaments.length === 0) {
            container.innerHTML = `
                <div class="empty-state">
                    <h3>Нет турниров</h3>
                    <p>Создайте первый турнир</p>
                </div>
            `;
            return;
        }

        container.innerHTML = tournaments.map(t => `
            <div class="card-item">
                <h3>${this.escapeHtml(t.name)}</h3>
                <p><strong>Описание:</strong> ${this.escapeHtml(t.description || '-')}</p>
                <p><strong>Даты:</strong> ${t.startDate} - ${t.endDate}</p>
                <p><strong>Статус:</strong> <span class="status status-${t.status.toLowerCase()}">${t.status}</span></p>
                <div class="card-actions">
                    <button class="btn btn-primary btn-sm" onclick="app.viewStandings(${t.id}, '${this.escapeHtml(t.name)}')">Таблица</button>
                    <button class="btn btn-primary btn-sm" onclick="app.recalculate(${t.id})">Пересчитать</button>
                    <button class="btn btn-danger btn-sm" onclick="app.deleteTournament(${t.id})">Удалить</button>
                </div>
            </div>
        `).join('');
    }

    showTournamentForm() {
        this.editingId = null;
        document.getElementById('tournament-form-title').textContent = 'Новый турнир';
        document.getElementById('tournament-form').reset();
        document.getElementById('tournament-form-container').classList.remove('hidden');
    }

    hideTournamentForm() {
        document.getElementById('tournament-form-container').classList.add('hidden');
    }

    async handleTournamentSubmit(e) {
        e.preventDefault();
        const data = {
            name: document.getElementById('tournament-name').value,
            description: document.getElementById('tournament-description').value,
            startDate: document.getElementById('tournament-start-date').value,
            endDate: document.getElementById('tournament-end-date').value
        };

        try {
            if (this.editingId) {
                await api.updateTournament(this.editingId, data);
                this.showToast('Турнир обновлен', 'success');
            } else {
                await api.createTournament(data);
                this.showToast('Турнир создан', 'success');
            }
            this.hideTournamentForm();
            await this.loadTournaments();
        } catch (error) {
            this.showToast(error.message, 'error');
        }
    }

    async deleteTournament(id) {
        if (!confirm('Вы уверены?')) return;
        
        try {
            await api.deleteTournament(id);
            this.showToast('Турнир удален', 'success');
            await this.loadTournaments();
        } catch (error) {
            this.showToast(error.message, 'error');
        }
    }

    async viewStandings(tournamentId, name) {
        try {
            const standings = await api.getStandings(tournamentId);
            this.currentTournamentId = tournamentId;
            document.getElementById('standings-title').textContent = `Турнирная таблица: ${name}`;
            
            document.getElementById('standings-body').innerHTML = standings.map(s => `
                <tr>
                    <td>${s.rank}</td>
                    <td>${this.escapeHtml(s.playerName)}</td>
                    <td>${this.escapeHtml(s.playerCountry || '-')}</td>
                    <td>${s.wins}</td>
                    <td>${s.losses}</td>
                    <td>${s.points}</td>
                </tr>
            `).join('');

            document.getElementById('tournaments-list').classList.add('hidden');
            document.getElementById('standings-container').classList.remove('hidden');
        } catch (error) {
            this.showToast(error.message, 'error');
        }
    }

    closeStandings() {
        document.getElementById('standings-container').classList.add('hidden');
        document.getElementById('tournaments-list').classList.remove('hidden');
    }

    async recalculate(tournamentId) {
        try {
            await api.recalculateStandings(tournamentId);
            this.showToast('Таблица пересчитана', 'success');
        } catch (error) {
            this.showToast(error.message, 'error');
        }
    }

    exportPDF() {
        if (!this.currentTournamentId) return;
        window.open(`http://localhost:8080/api/tournaments/${this.currentTournamentId}/export/pdf`, '_blank');
    }

    exportDOCX() {
        if (!this.currentTournamentId) return;
        window.open(`http://localhost:8080/api/tournaments/${this.currentTournamentId}/export/docx`, '_blank');
    }

    // ==================== PLAYERS ====================
    async loadPlayers() {
        try {
            const players = await api.getPlayers();
            this.renderPlayers(players);
        } catch (error) {
            console.error('Error loading players:', error);
        }
    }

    renderPlayers(players) {
        const container = document.getElementById('players-list');
        
        if (players.length === 0) {
            container.innerHTML = `
                <div class="empty-state">
                    <h3>Нет игроков</h3>
                    <p>Добавьте первого игрока</p>
                </div>
            `;
            return;
        }

        container.innerHTML = players.map(p => `
            <div class="card-item">
                <h3>${this.escapeHtml(p.name)}</h3>
                <p><strong>Email:</strong> ${this.escapeHtml(p.email)}</p>
                <p><strong>Страна:</strong> ${this.escapeHtml(p.country || '-')}</p>
                <div class="card-actions">
                    <button class="btn btn-danger btn-sm" onclick="app.deletePlayer(${p.id})">Удалить</button>
                </div>
            </div>
        `).join('');
    }

    showPlayerForm() {
        this.editingId = null;
        document.getElementById('player-form-title').textContent = 'Новый игрок';
        document.getElementById('player-form').reset();
        document.getElementById('player-form-container').classList.remove('hidden');
    }

    hidePlayerForm() {
        document.getElementById('player-form-container').classList.add('hidden');
    }

    async handlePlayerSubmit(e) {
        e.preventDefault();
        const data = {
            name: document.getElementById('player-name').value,
            email: document.getElementById('player-email').value,
            country: document.getElementById('player-country').value
        };

        try {
            await api.createPlayer(data);
            this.showToast('Игрок добавлен', 'success');
            this.hidePlayerForm();
            await this.loadPlayers();
        } catch (error) {
            this.showToast(error.message, 'error');
        }
    }

    async deletePlayer(id) {
        if (!confirm('Вы уверены?')) return;
        
        try {
            await api.deletePlayer(id);
            this.showToast('Игрок удален', 'success');
            await this.loadPlayers();
        } catch (error) {
            this.showToast(error.message, 'error');
        }
    }

    // ==================== JUDGES ====================
    async loadJudges() {
        try {
            const judges = await api.getJudges();
            this.renderJudges(judges);
        } catch (error) {
            console.error('Error loading judges:', error);
        }
    }

    renderJudges(judges) {
        const container = document.getElementById('judges-list');
        
        if (judges.length === 0) {
            container.innerHTML = `
                <div class="empty-state">
                    <h3>Нет судей</h3>
                    <p>Добавьте первого судью</p>
                </div>
            `;
            return;
        }

        container.innerHTML = judges.map(j => `
            <div class="card-item">
                <h3>${this.escapeHtml(j.name)}</h3>
                <p><strong>Email:</strong> ${this.escapeHtml(j.email)}</p>
                <p><strong>Лицензия:</strong> ${this.escapeHtml(j.licenseNumber || '-')}</p>
                <div class="card-actions">
                    <button class="btn btn-danger btn-sm" onclick="app.deleteJudge(${j.id})">Удалить</button>
                </div>
            </div>
        `).join('');
    }

    showJudgeForm() {
        this.editingId = null;
        document.getElementById('judge-form-title').textContent = 'Новый судья';
        document.getElementById('judge-form').reset();
        document.getElementById('judge-form-container').classList.remove('hidden');
    }

    hideJudgeForm() {
        document.getElementById('judge-form-container').classList.add('hidden');
    }

    async handleJudgeSubmit(e) {
        e.preventDefault();
        const data = {
            name: document.getElementById('judge-name').value,
            email: document.getElementById('judge-email').value,
            licenseNumber: document.getElementById('judge-license').value
        };

        try {
            await api.createJudge(data);
            this.showToast('Судья добавлен', 'success');
            this.hideJudgeForm();
            await this.loadJudges();
        } catch (error) {
            this.showToast(error.message, 'error');
        }
    }

    async deleteJudge(id) {
        if (!confirm('Вы уверены?')) return;
        
        try {
            await api.deleteJudge(id);
            this.showToast('Судья удален', 'success');
            await this.loadJudges();
        } catch (error) {
            this.showToast(error.message, 'error');
        }
    }

    // ==================== MATCHES ====================
    async loadMatches() {
        try {
            const matches = await api.getMatches();
            this.renderMatches(matches);
        } catch (error) {
            console.error('Error loading matches:', error);
        }
    }

    renderMatches(matches) {
        const container = document.getElementById('matches-list');
        
        if (matches.length === 0) {
            container.innerHTML = `
                <div class="empty-state">
                    <h3>Нет матчей</h3>
                    <p>Создайте первый матч</p>
                </div>
            `;
            return;
        }

        container.innerHTML = matches.map(m => `
            <div class="card-item">
                <h3>Матч #${m.id}</h3>
                <p><strong>Турнир:</strong> ${this.escapeHtml(m.tournament?.name || m.tournamentId)}</p>
                <p><strong>Игроки:</strong> ${this.escapeHtml(m.player1?.name || m.player1Id)} vs ${this.escapeHtml(m.player2?.name || m.player2Id)}</p>
                <p><strong>Победитель:</strong> ${m.winner ? this.escapeHtml(m.winner.name) : '-'}</p>
                <p><strong>Счет:</strong> ${this.escapeHtml(m.score || '-')}</p>
                <p><strong>Статус:</strong> <span class="status status-${m.status.toLowerCase()}">${m.status}</span></p>
                <div class="card-actions">
                    <button class="btn btn-danger btn-sm" onclick="app.deleteMatch(${m.id})">Удалить</button>
                </div>
            </div>
        `).join('');
    }

    async showMatchForm() {
        try {
            const [tournaments, players, judges] = await Promise.all([
                api.getTournaments(),
                api.getPlayers(),
                api.getJudges()
            ]);

            document.getElementById('match-tournament').innerHTML = tournaments
                .map(t => `<option value="${t.id}">${this.escapeHtml(t.name)}</option>`).join('');
            document.getElementById('match-player1').innerHTML = players
                .map(p => `<option value="${p.id}">${this.escapeHtml(p.name)}</option>`).join('');
            document.getElementById('match-player2').innerHTML = players
                .map(p => `<option value="${p.id}">${this.escapeHtml(p.name)}</option>`).join('');
            document.getElementById('match-judge').innerHTML = judges
                .map(j => `<option value="${j.id}">${this.escapeHtml(j.name)}</option>`).join('');

            document.getElementById('match-form-container').classList.remove('hidden');
        } catch (error) {
            this.showToast('Ошибка загрузки данных формы', 'error');
        }
    }

    hideMatchForm() {
        document.getElementById('match-form-container').classList.add('hidden');
    }

    async handleMatchSubmit(e) {
        e.preventDefault();
        const data = {
            tournamentId: parseInt(document.getElementById('match-tournament').value),
            player1Id: parseInt(document.getElementById('match-player1').value),
            player2Id: parseInt(document.getElementById('match-player2').value),
            judgeId: parseInt(document.getElementById('match-judge').value),
            matchDate: new Date().toISOString()
        };

        if (data.player1Id === data.player2Id) {
            this.showToast('Игроки должны быть разными', 'error');
            return;
        }

        try {
            await api.createMatch(data);
            this.showToast('Матч создан', 'success');
            this.hideMatchForm();
            await this.loadMatches();
        } catch (error) {
            this.showToast(error.message, 'error');
        }
    }

    async deleteMatch(id) {
        if (!confirm('Вы уверены?')) return;
        
        try {
            await api.deleteMatch(id);
            this.showToast('Матч удален', 'success');
            await this.loadMatches();
        } catch (error) {
            this.showToast(error.message, 'error');
        }
    }

    escapeHtml(text) {
        if (!text) return '';
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }
}

const app = new App();
window.app = app;
export default app;
