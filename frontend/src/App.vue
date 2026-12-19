<script setup>
import { computed, onMounted, ref } from 'vue'

const token = ref(localStorage.getItem('gosnappay_token') || '')
const username = ref(localStorage.getItem('gosnappay_username') || '')
const activeView = ref('dashboard')
const authMode = ref('login')
const loading = ref(false)
const notice = ref('')
const authForm = ref({ username: '', password: '', role: 'USER' })
const stats = ref({ users: 0, payments: 0 })
const cardForm = ref({ cardNumber: '', expiry: '', cvv: '' })
const cardToken = ref(localStorage.getItem('gosnappay_card_token') || '')
const paymentForm = ref({ amount: 49.99, merchantName: 'Test Merchant', description: 'Test payment' })
const billingForm = ref({ amount: 19.99, merchantName: 'Test Merchant', subscriptionType: 'MONTHLY' })
const subscriptionId = ref(localStorage.getItem('gosnappay_subscription_id') || '1')
const fraudForm = ref({ amount: 15000, location: 'Singapore' })
const result = ref(null)

const nav = [
  ['dashboard', 'Dashboard'],
  ['cards', 'Cards'],
  ['payments', 'Payments'],
  ['billing', 'Billing'],
  ['fraud', 'Fraud check']
]

const isAuthenticated = computed(() => Boolean(token.value))

async function api(path, options = {}) {
  const headers = { ...(options.headers || {}) }
  if (options.body) headers['Content-Type'] = 'application/json'
  if (token.value) headers.Authorization = `Bearer ${token.value}`
  const response = await fetch(path, { ...options, headers })
  const text = await response.text()
  let data = text
  try { data = text ? JSON.parse(text) : null } catch {}
  if (!response.ok) throw new Error(typeof data === 'string' ? data : 'Request failed')
  return data
}

function flash(message) {
  notice.value = message
  window.setTimeout(() => { if (notice.value === message) notice.value = '' }, 3500)
}

async function submitAuth() {
  loading.value = true
  try {
    if (authMode.value === 'register') {
      await api('/auth/register', { method: 'POST', body: JSON.stringify(authForm.value) })
      authMode.value = 'login'
      flash('Account created. Please log in.')
    } else {
      const data = await api('/auth/login', {
        method: 'POST',
        body: JSON.stringify({ username: authForm.value.username, password: authForm.value.password })
      })
      token.value = data.token
      username.value = data.username
      localStorage.setItem('gosnappay_token', data.token)
      localStorage.setItem('gosnappay_username', data.username)
      flash(`Welcome, ${data.username}`)
      await loadStats()
    }
  } catch (error) {
    flash(error.message || 'Authentication failed')
  } finally {
    loading.value = false
  }
}

function logout() {
  token.value = ''
  username.value = ''
  cardToken.value = ''
  localStorage.removeItem('gosnappay_token')
  localStorage.removeItem('gosnappay_username')
  localStorage.removeItem('gosnappay_card_token')
}

async function loadStats() {
  if (!token.value) return
  try { stats.value = await api('/api/dashboard/stats') } catch (error) { flash(error.message) }
}

async function tokenizeCard() {
  loading.value = true
  try {
    const data = await api('/card/tokenize', { method: 'POST', body: JSON.stringify(cardForm.value) })
    cardToken.value = data.token
    localStorage.setItem('gosnappay_card_token', data.token)
    result.value = data
    flash('Card tokenized successfully')
  } catch (error) { flash(error.message) }
  finally { loading.value = false }
}

async function makePayment(endpoint) {
  loading.value = true
  try {
    const data = await api(`/payment/${endpoint}`, {
      method: 'POST',
      body: JSON.stringify({ ...paymentForm.value, cardToken: cardToken.value })
    })
    result.value = data
    await loadStats()
    flash('Payment processed')
  } catch (error) { flash(error.message) }
  finally { loading.value = false }
}

async function subscribe() {
  loading.value = true
  try {
    const data = await api('/billing/subscribe', {
      method: 'POST',
      body: JSON.stringify({ ...billingForm.value, username: username.value, cardToken: cardToken.value })
    })
    subscriptionId.value = String(data.id)
    localStorage.setItem('gosnappay_subscription_id', data.id)
    result.value = data
    flash('Subscription created')
  } catch (error) { flash(error.message) }
  finally { loading.value = false }
}

async function updateSubscription(action) {
  loading.value = true
  try {
    const data = await api(`/billing/${action}/${subscriptionId.value}`, { method: 'PUT' })
    result.value = data
    flash(`Subscription ${action === 'cancel' ? 'cancelled' : 'reactivated'}`)
  } catch (error) { flash(error.message) }
  finally { loading.value = false }
}

async function checkFraud() {
  loading.value = true
  try {
    result.value = await api('/api/fraud/check', {
      method: 'POST',
      body: JSON.stringify({ ...fraudForm.value, userId: username.value })
    })
  } catch (error) { flash(error.message) }
  finally { loading.value = false }
}

onMounted(() => { if (token.value) loadStats() })
</script>

<template>
  <main v-if="!isAuthenticated" class="auth-shell">
    <section class="brand-panel">
      <div class="brand-mark">S</div>
      <p class="eyebrow">PAYMENT OPERATIONS</p>
      <h1>Money movement,<br><em>made clear.</em></h1>
      <p class="brand-copy">A focused workspace for cards, payments, subscriptions, and fraud checks.</p>
    </section>
    <section class="auth-panel">
      <div class="auth-card">
        <p class="eyebrow">WELCOME TO GOSNAPPAY</p>
        <h2>{{ authMode === 'login' ? 'Sign in' : 'Create account' }}</h2>
        <div class="auth-tabs">
          <button :class="{ active: authMode === 'login' }" @click="authMode = 'login'">Sign in</button>
          <button :class="{ active: authMode === 'register' }" @click="authMode = 'register'">Register</button>
        </div>
        <form @submit.prevent="submitAuth">
          <label>Username<input v-model="authForm.username" autocomplete="username" required></label>
          <label>Password<input v-model="authForm.password" type="password" autocomplete="current-password" required></label>
          <label v-if="authMode === 'register'">Role
            <select v-model="authForm.role"><option>USER</option><option>ADMIN</option></select>
          </label>
          <button class="primary" :disabled="loading">{{ loading ? 'Please wait…' : (authMode === 'login' ? 'Sign in' : 'Create account') }}</button>
        </form>
      </div>
    </section>
  </main>

  <div v-else class="app-shell">
    <aside>
      <div class="logo"><div class="brand-mark">S</div><strong>goSnapPay</strong></div>
      <nav>
        <button v-for="[key, label] in nav" :key="key" :class="{ active: activeView === key }" @click="activeView = key">
          {{ label }}
        </button>
      </nav>
      <div class="user-chip"><span>{{ username.slice(0, 1).toUpperCase() }}</span><div><strong>{{ username }}</strong><small>Workspace user</small></div></div>
    </aside>

    <section class="workspace">
      <header>
        <div><p class="eyebrow">WORKSPACE</p><h2>{{ nav.find(item => item[0] === activeView)?.[1] }}</h2></div>
        <button class="text-button" @click="logout">Sign out</button>
      </header>

      <div v-if="activeView === 'dashboard'" class="content">
        <div class="hero-row">
          <div><p class="eyebrow">OVERVIEW</p><h3>Good to see you, {{ username }}.</h3><p>Here is the current snapshot of your workspace.</p></div>
          <button class="primary small" @click="loadStats">Refresh data</button>
        </div>
        <div class="metric-grid">
          <article><small>TOTAL USERS</small><strong>{{ stats.users }}</strong><p>Registered accounts</p></article>
          <article><small>PAYMENTS</small><strong>{{ stats.payments }}</strong><p>Recorded payments</p></article>
        </div>
      </div>

      <div v-else-if="activeView === 'cards'" class="content split">
        <form class="panel" @submit.prevent="tokenizeCard">
          <p class="eyebrow">CARD VAULT</p><h3>Tokenize a card</h3>
          <label>Card number<input v-model="cardForm.cardNumber" inputmode="numeric" placeholder="4111111111111111" required></label>
          <div class="form-row"><label>Expiry<input v-model="cardForm.expiry" placeholder="12/30" required></label><label>CVV<input v-model="cardForm.cvv" type="password" placeholder="123" required></label></div>
          <button class="primary" :disabled="loading">Tokenize card</button>
        </form>
        <aside class="panel token-panel"><p class="eyebrow">ACTIVE TOKEN</p><h3>{{ cardToken ? 'Card ready' : 'No card selected' }}</h3><code>{{ cardToken || 'Tokenize a card to continue' }}</code></aside>
      </div>

      <div v-else-if="activeView === 'payments'" class="content split">
        <form class="panel" @submit.prevent="makePayment('pay')">
          <p class="eyebrow">NEW PAYMENT</p><h3>Process a charge</h3>
          <label>Amount<input v-model.number="paymentForm.amount" type="number" step="0.01" required></label>
          <label>Merchant<input v-model="paymentForm.merchantName" required></label>
          <label>Description<input v-model="paymentForm.description" required></label>
          <p class="hint">Card token: {{ cardToken ? 'selected' : 'none — tokenize a card first' }}</p>
          <div class="button-row"><button class="primary" :disabled="loading || !cardToken" type="submit">Pay</button><button class="secondary" :disabled="loading || !cardToken" type="button" @click="makePayment('charge')">Charge</button></div>
        </form>
        <div class="panel"><p class="eyebrow">LATEST RESULT</p><pre>{{ result ? JSON.stringify(result, null, 2) : 'No recent result' }}</pre></div>
      </div>

      <div v-else-if="activeView === 'billing'" class="content split">
        <form class="panel" @submit.prevent="subscribe">
          <p class="eyebrow">SUBSCRIPTION</p><h3>Create plan</h3>
          <label>Amount<input v-model.number="billingForm.amount" type="number" step="0.01" required></label>
          <label>Merchant<input v-model="billingForm.merchantName" required></label>
          <label>Cycle<select v-model="billingForm.subscriptionType"><option>WEEKLY</option><option>MONTHLY</option><option>YEARLY</option></select></label>
          <button class="primary" :disabled="loading || !cardToken">Subscribe</button>
        </form>
        <div class="panel">
          <p class="eyebrow">SUBSCRIPTION CONTROL</p><h3>Manage subscription</h3>
          <label>ID<input v-model="subscriptionId"></label>
          <div class="button-row"><button class="secondary" @click="updateSubscription('cancel')">Cancel</button><button class="primary" @click="updateSubscription('reactivate')">Reactivate</button></div>
          <pre>{{ result ? JSON.stringify(result, null, 2) : 'No recent result' }}</pre>
        </div>
      </div>

      <div v-else-if="activeView === 'fraud'" class="content split">
        <form class="panel" @submit.prevent="checkFraud">
          <p class="eyebrow">RISK ENGINE</p><h3>Check a transaction</h3>
          <label>Amount<input v-model.number="fraudForm.amount" type="number" step="0.01" required></label>
          <label>Location<input v-model="fraudForm.location" required></label>
          <button class="primary">Run check</button>
        </form>
        <div class="panel"><p class="eyebrow">ASSESSMENT</p><h3>{{ result || 'Awaiting check' }}</h3></div>
      </div>
    </section>
  </div>
  <div v-if="notice" class="toast">{{ notice }}</div>
</template>
