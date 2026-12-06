import './App.css'
import { useEffect, useState, useRef } from 'react'
import {
  BrowserRouter,
  Routes,
  Route,
  Link,
  useParams,
  useNavigate
} from 'react-router-dom'
import api from './services/api'

// =============================
// HOMEPAGE
// =============================
function Home() {
  const [temples, setTemples] = useState([])
  const [searchTerm, setSearchTerm] = useState('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    api.get('/temples')
      .then((response) => {
        setTemples(response.data)
      })
      .catch((err) => {
        console.error('Error fetching temples:', err)
        setError('Unable to load temples. Please try again.')
      })
      .finally(() => {
        setLoading(false)
      })
  }, [])

  const filteredTemples = temples.filter((temple) => {
    const search = searchTerm.toLowerCase()

    return (
      temple.name?.toLowerCase().includes(search) ||
      temple.city?.toLowerCase().includes(search) ||
      temple.state?.toLowerCase().includes(search) ||
      temple.address?.toLowerCase().includes(search)
    )
  })

  return (
    <div className="app">

      {/* NAVBAR */}
      <nav className="navbar">
        <Link to="/" className="logo">
          <span className="logo-icon">ॐ</span>
          TempleConnect
        </Link>

        <div className="nav-links">
          <a href="#home">Home</a>
          <a href="#temples">Temples</a>
          <a href="#about">About</a>
          <a href="#contact">Contact</a>
        </div>

        <div className="nav-actions">
          <Link to="/login" className="login-link">
            Login
          </Link>

          <Link to="/register" className="register-btn">
            Get Started
          </Link>
        </div>
      </nav>

      {/* HERO SECTION */}
      <section className="hero" id="home">
        <div className="hero-content">

          <span className="eyebrow">
            YOUR SPIRITUAL JOURNEY STARTS HERE
          </span>

          <h1>
            Discover Sacred Places.
            <br />
            <span>Experience Divine Journeys.</span>
          </h1>

          <p>
            Explore famous temples, discover pilgrimage destinations
            and plan your spiritual journey — all in one place.
          </p>

          {/* SEARCH */}
          <div className="search-box">
            <span>🔍</span>

            <input
              type="text"
              placeholder="Search temples, cities or destinations..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
            />

            <button
  type="button"
  onClick={() => {
    document.getElementById('temples')?.scrollIntoView({
      behavior: 'smooth'
    })
  }}
>
  Search
</button>
          </div>

        </div>
      </section>

      {/* TEMPLES SECTION */}
      <section className="temples-section" id="temples">

        <div className="section-heading">
          <div>
            <span className="eyebrow">EXPLORE INDIA</span>
            <h2>Popular Temple Destinations</h2>
            <p>
              Discover India's most loved spiritual destinations.
            </p>
          </div>
        </div>

        {loading && <p>Loading temples...</p>}

        {error && <p>{error}</p>}

        {!loading && !error && filteredTemples.length === 0 && (
          <p>
            {searchTerm
              ? 'No temples found for your search.'
              : 'No temples are currently available.'}
          </p>
        )}

        {/* TEMPLE GRID */}
        {!loading && !error && filteredTemples.length > 0 && (
          <div className="temple-grid">

            {filteredTemples.map((temple) => (
              <article className="temple-card" key={temple.id}>

                <div className="temple-image">
                  {temple.imageUrl ? (
                    <img
                      src={temple.imageUrl}
                      alt={temple.name}
                    />
                  ) : (
                    <div className="temple-image-placeholder">
                      🛕
                    </div>
                  )}
                </div>

                <div className="temple-info">
                  <h3>{temple.name}</h3>

                  <p>
                    📍 {temple.city}, {temple.state}
                  </p>

                  <Link to={`/temples/${temple.id}`}>
                    Explore destination →
                  </Link>
                </div>

              </article>
            ))}

          </div>
        )}

      </section>

      {/* ABOUT / FEATURES SECTION */}
      <section className="journey-section" id="about">

        <span className="eyebrow">
          ONE PLATFORM, MANY POSSIBILITIES
        </span>

        <h2>Everything for Your Pilgrimage</h2>

        <div className="feature-grid">

          <div className="feature-card">
            <span>🛕</span>
            <h3>Temple Bookings</h3>
            <p>
              Find official temple booking websites in one place.
            </p>
          </div>

          <div className="feature-card">
            <span>🚌</span>
            <h3>Travel Planning</h3>
            <p>
              Explore transport options for your journey.
            </p>
          </div>

          <div className="feature-card">
            <span>🗺️</span>
            <h3>Nearby Places</h3>
            <p>
              Discover attractions around temples.
            </p>
          </div>

          <div className="feature-card">
            <span>🤖</span>
            <h3>AI Assistance</h3>
            <p>
              Get help planning your spiritual journey.
            </p>
          </div>

        </div>
      </section>

      {/* FOOTER */}
      <footer id="contact">

        <Link to="/" className="logo">
          <span className="logo-icon">ॐ</span>
          TempleConnect
        </Link>

        <p>Your spiritual journey, connected.</p>

        <p>© 2026 TempleConnect. All rights reserved.</p>

      </footer>

    </div>
  )
}


// =============================
// TEMPLE DETAILS PAGE
// =============================
function TempleDetails() {
  const { id } = useParams()

  const [temple, setTemple] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const [nearbyCategory, setNearbyCategory] = useState('hotels')
  const [nearbyKeyword, setNearbyKeyword] = useState('')
  const [nearbyMapUrl, setNearbyMapUrl] = useState('')
  const nearbyMapRef = useRef(null)

  useEffect(() => {
    setLoading(true)
    setError('')

    api.get(`/temples/${id}`)
      .then((response) => {
        setTemple(response.data)
      })
      .catch((err) => {
        console.error('Error fetching temple:', err)
        setError('Unable to load temple details.')
      })
      .finally(() => {
        setLoading(false)
      })
  }, [id])

  useEffect(() => {
  if (nearbyMapUrl && nearbyMapRef.current) {
    nearbyMapRef.current.scrollIntoView({
      behavior: 'smooth',
      block: 'start'
    })
  }
}, [nearbyMapUrl])

  if (loading) return <p>Loading temple details...</p>

  if (error) return <p>{error}</p>

  if (!temple) return <p>Temple not found.</p>

  const nearbyLocation =
  temple.address ||
  `${temple.name}, ${temple.city}, ${temple.state}`

  const searchNearbyPlaces = () => {
  const searchText = nearbyKeyword.trim()

  const query = searchText
    ? `${searchText} near ${nearbyLocation}`
    : `${nearbyCategory} near ${nearbyLocation}`

  setNearbyMapUrl(
    `https://www.google.com/maps?q=${encodeURIComponent(query)}&output=embed`
  )
}

  return (
    <div className="app">

      {/* NAVBAR */}
      <nav className="navbar">
        <Link to="/" className="logo">
          <span className="logo-icon">ॐ</span>
          TempleConnect
        </Link>

        <div className="nav-links">
          <Link to="/">Home</Link>
          <Link to="/#temples">Temples</Link>
        </div>
      </nav>

      {/* TEMPLE DETAILS */}
      <section className="temples-section">

        <div className="temple-details">

          <h1>{temple.name}</h1>

          {temple.imageUrl && (
            <img
              src={temple.imageUrl}
              alt={temple.name}
              className="temple-detail-image"
            />
          )}

          {/* DESCRIPTION */}
          <h2>About the Temple</h2>

          <p>{temple.description}</p>

          {/* LOCATION */}
          <h2>Location</h2>

          <p className="temple-address">
            📍 {temple.address}
          </p>

          <a
            className="map-link"
            href={`https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(
              temple.address || `${temple.name}, ${temple.city}`
            )}`}
            target="_blank"
            rel="noopener noreferrer"
          >
            📍 View on Google Maps →
          </a>

          <p>
            <strong>City:</strong> {temple.city}
          </p>

          <p>
            <strong>State:</strong> {temple.state}
          </p>

          {/* OFFICIAL BOOKING */}
          {temple.officialBookingUrl && (
            <a
              href={temple.officialBookingUrl}
              target="_blank"
              rel="noopener noreferrer"
              className="register-btn"
            >
              Visit Official Booking Website →
            </a>
          )}

          {/* NEARBY PLACES */}
<h2>Nearby Places</h2>

<div className="nearby-search">

  <input
    type="text"
    placeholder={`Search ${nearbyCategory} near ${temple.name}`}
    value={nearbyKeyword}
    onChange={(e) => setNearbyKeyword(e.target.value)}
  />

  <select
    value={nearbyCategory}
    onChange={(e) => setNearbyCategory(e.target.value)}
  >
    <option value="hotels">Hotels</option>
    <option value="restaurants">Restaurants</option>
    <option value="tourist places">Tourist Places</option>
    <option value="transport">Transport</option>
    <option value="hospitals">Hospitals</option>
    <option value="ATMs">ATMs</option>
    <option value="bus stations">Bus Stations</option>
  </select>

  <button type="button" onClick={searchNearbyPlaces}>
    Search Nearby
  </button>

</div>


<div className="nearby-quick-buttons">
  <button type="button" onClick={() => setNearbyCategory('hotels')}>
    🏨 Hotels
  </button>

  <button type="button" onClick={() => setNearbyCategory('restaurants')}>
    🍽️ Restaurants
  </button>

  <button type="button" onClick={() => setNearbyCategory('hospitals')}>
    🏥 Hospitals
  </button>

  <button type="button" onClick={() => setNearbyCategory('ATMs')}>
    🏧 ATMs
  </button>

  <button type="button" onClick={() => setNearbyCategory('bus stations')}>
    🚌 Bus Stations
  </button>
</div>


<div className="nearby-places">

            {/* HOTELS */}
            <div className="nearby-card">
              <h3>🏨 Accommodation</h3>
              <p>
                Find hotels, lodges and guest houses nearby.
              </p>

              <a
                href={`https://www.google.com/maps/search/hotels+near+${encodeURIComponent(
                  nearbyLocation
                )}`}
                target="_blank"
                rel="noopener noreferrer"
              >
                Find Hotels →
              </a>
            </div>

            {/* RESTAURANTS */}
            <div className="nearby-card">
              <h3>🍽️ Restaurants</h3>

              <p>
                Explore restaurants and food options nearby.
              </p>

              <a
                href={`https://www.google.com/maps/search/restaurants+near+${encodeURIComponent(
                  nearbyLocation
                )}`}
                target="_blank"
                rel="noopener noreferrer"
              >
                Find Restaurants →
              </a>
            </div>

            {/* TOURIST PLACES */}
            <div className="nearby-card">
              <h3>🏛️ Tourist Attractions</h3>
              <p>
                Discover nearby sightseeing places.
              </p>

              <a
                href={`https://www.google.com/maps/search/tourist+places+near+${encodeURIComponent(
                  nearbyLocation
                )}`}
                target="_blank"
                rel="noopener noreferrer"
              >
                Explore Places →
              </a>
            </div>

            {/* TRANSPORT */}
            <div className="nearby-card">
              <h3>🚌 Transport</h3>

              <p>
                Find bus stations, taxi services and transport options.
              </p>

              <a
                href={`https://www.google.com/maps/search/transport+near+${encodeURIComponent(
                  nearbyLocation
                )}`}
                target="_blank"
                rel="noopener noreferrer"
              >
                Find Transport →
              </a>
            </div>

          </div>

          {nearbyMapUrl && (
  <div className="nearby-map" ref={nearbyMapRef}>
    <h2>Nearby Places Map</h2>
    <iframe
      src={nearbyMapUrl}
      width="100%"
      height="450"
      style={{ border: 0, borderRadius: '12px' }}
      allowFullScreen
      loading="lazy"
      referrerPolicy="no-referrer-when-downgrade"
      title="Nearby Places Map"
    />
  </div>
)}

          {/* BACK */}
          <p>
            <Link to="/">← Back to all temples</Link>
          </p>

        </div>

      </section>

    </div>
  )
}


// =============================
// LOGIN PAGE
// =============================
function Login() {
  const navigate = useNavigate()

  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const handleLogin = async (e) => {
    e.preventDefault()

    setError('')
    setLoading(true)

    try {
      const response = await api.post('/users/login', {
        email,
        password
      })

      localStorage.setItem('token', response.data.token)

      alert('Login successful!')

      navigate('/')
    } catch (err) {
      setError(
        err.response?.data?.message ||
        'Login failed. Please try again.'
      )
    } finally {
      setLoading(false)
    }
  }

  return (
    <section className="auth-section">

      <div className="auth-card">

        <h1>Welcome Back</h1>

        <p>
          Login to continue your spiritual journey.
        </p>

        {error && (
          <p className="auth-error">{error}</p>
        )}

        <form onSubmit={handleLogin}>

          <label>Email Address</label>

          <input
            type="email"
            placeholder="Enter your email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
          />

          <label>Password</label>

          <input
            type="password"
            placeholder="Enter your password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />

          <button type="submit" disabled={loading}>
            {loading ? 'Logging in...' : 'Login'}
          </button>

        </form>

        <p>
          <Link to="/forgot-password">
            Forgot Password?
          </Link>
        </p>

        <p>
          Don't have an account?{' '}
          <Link to="/register">
            Create Account
          </Link>
        </p>

      </div>

    </section>
  )
}


// =============================
// FORGOT PASSWORD PAGE
// =============================
function ForgotPassword() {
  const navigate = useNavigate()

  const [email, setEmail] = useState('')
  const [otp, setOtp] = useState('')
  const [newPassword, setNewPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')

  const [step, setStep] = useState(1)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const [loading, setLoading] = useState(false)

  // SEND OTP
  const handleSendOtp = async (e) => {
    e.preventDefault()

    setError('')
    setMessage('')
    setLoading(true)

    try {
      await api.post('/users/password/forgot', null, {
        params: { email }
      })

      setMessage('OTP sent to your email address.')
      setStep(2)
    } catch (err) {
      setError(
        err.response?.data?.message ||
        'Unable to send OTP. Please try again.'
      )
    } finally {
      setLoading(false)
    }
  }

  // RESET PASSWORD
  const handleResetPassword = async (e) => {
    e.preventDefault()

    setError('')
    setMessage('')

    if (newPassword !== confirmPassword) {
      setError('Passwords do not match.')
      return
    }

    if (newPassword.length < 8) {
      setError('Password must contain at least 8 characters.')
      return
    }

    setLoading(true)

    try {
      await api.post('/users/password/reset', null, {
        params: {
          email,
          otp,
          newPassword
        }
      })

      setStep(3)

      setMessage('Your password has been reset successfully!')
    } catch (err) {
      setError(
        err.response?.data?.message ||
        'Invalid or expired OTP. Please try again.'
      )
    } finally {
      setLoading(false)
    }
  }

  return (
    <section className="auth-section">

      <div className="auth-card">

        {/* STEP 1 */}
        {step === 1 && (
          <>
            <h1>Forgot Password?</h1>

            <p>
              Enter your email to receive a password reset OTP.
            </p>

            {error && (
              <p className="auth-error">{error}</p>
            )}

            <form onSubmit={handleSendOtp}>

              <label>Email Address</label>

              <input
                type="email"
                placeholder="Enter your registered email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
              />

              <button type="submit" disabled={loading}>
                {loading ? 'Sending OTP...' : 'Send OTP'}
              </button>

            </form>
          </>
        )}

        {/* STEP 2 */}
        {step === 2 && (
          <>
            <h1>Reset Your Password</h1>

            <p>
              Enter the OTP sent to your email and create a new password.
            </p>

            {message && <p>{message}</p>}

            {error && (
              <p className="auth-error">{error}</p>
            )}

            <form onSubmit={handleResetPassword}>

              <label>Email Address</label>

              <input
                type="email"
                value={email}
                readOnly
              />

              <label>OTP</label>

              <input
                type="text"
                placeholder="Enter 6-digit OTP"
                value={otp}
                onChange={(e) => setOtp(e.target.value)}
                maxLength={6}
                required
              />

              <label>New Password</label>

              <input
                type="password"
                placeholder="Enter new password"
                value={newPassword}
                onChange={(e) => setNewPassword(e.target.value)}
                minLength={8}
                required
              />

              <label>Confirm New Password</label>

              <input
                type="password"
                placeholder="Confirm new password"
                value={confirmPassword}
                onChange={(e) => setConfirmPassword(e.target.value)}
                minLength={8}
                required
              />

              <button type="submit" disabled={loading}>
                {loading ? 'Resetting Password...' : 'Reset Password'}
              </button>

            </form>
          </>
        )}

        {/* STEP 3 */}
        {step === 3 && (
          <>
            <h1>Password Reset Successful!</h1>

            <p>{message}</p>

            <button
              type="button"
              onClick={() => navigate('/login')}
            >
              Go to Login
            </button>
          </>
        )}

        {/* BACK TO LOGIN */}
        {step !== 3 && (
          <p>
            <Link to="/login">
              Back to Login
            </Link>
          </p>
        )}

      </div>

    </section>
  )
}


// =============================
// REGISTER PAGE
// =============================
function Register() {
  const navigate = useNavigate()

  const [fullName, setFullName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const handleRegister = async (e) => {
    e.preventDefault()

    setError('')

    if (password !== confirmPassword) {
      setError('Passwords do not match!')
      return
    }

    if (password.length < 8) {
      setError('Password must contain at least 8 characters.')
      return
    }

    setLoading(true)

    try {
      await api.post('/users/register', {
        fullName,
        email,
        passwordHash: password
      })

      alert('Registration successful! Please login.')

      navigate('/login')
    } catch (err) {
      setError(
        err.response?.data?.message ||
        'Registration failed. Please try again.'
      )
    } finally {
      setLoading(false)
    }
  }

  return (
    <section className="auth-section">

      <div className="auth-card">

        <h1>Create Account</h1>

        <p>
          Join TempleConnect and plan your spiritual journey.
        </p>

        {error && (
          <p className="auth-error">{error}</p>
        )}

        <form onSubmit={handleRegister}>

          <label>Full Name</label>

          <input
            type="text"
            placeholder="Enter your full name"
            value={fullName}
            onChange={(e) => setFullName(e.target.value)}
            required
          />

          <label>Email Address</label>

          <input
            type="email"
            placeholder="Enter your email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
          />

          <label>Password</label>

          <input
            type="password"
            placeholder="Create a password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            minLength={8}
            required
          />

          <label>Confirm Password</label>

          <input
            type="password"
            placeholder="Confirm your password"
            value={confirmPassword}
            onChange={(e) => setConfirmPassword(e.target.value)}
            minLength={8}
            required
          />

          <button type="submit" disabled={loading}>
            {loading ? 'Creating Account...' : 'Register'}
          </button>

        </form>

        <p>
          Already have an account?{' '}
          <Link to="/login">
            Login
          </Link>
        </p>

      </div>

    </section>
  )
}


// =============================
// MAIN APPLICATION
// =============================
function App() {
  return (
    <BrowserRouter>

      <Routes>

        <Route path="/" element={<Home />} />

        <Route
          path="/temples/:id"
          element={<TempleDetails />}
        />

        <Route
          path="/login"
          element={<Login />}
        />

        <Route
          path="/register"
          element={<Register />}
        />

        <Route
          path="/forgot-password"
          element={<ForgotPassword />}
        />

      </Routes>

    </BrowserRouter>
  )

}

export default App