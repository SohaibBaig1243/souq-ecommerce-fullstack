const express = require('express')
const bodyParser = require('body-parser')
const cors = require('cors')
require('dotenv').config();

const app = express();

// Enable CORS (allow requests from devices & emulator)
app.use(cors());

// Allow parsing JSON and urlencoded bodies
app.use(bodyParser.urlencoded({ extended: false }))
app.use(bodyParser.json())

// Serve static image folders
app.use('/storage_user', express.static('storage_user'));
app.use('/storage_product', express.static('storage_product'));
app.use('/storage_poster', express.static('storage_poster'));

// Import routers
const userRouter = require('./api/routes/users')
const productRouter = require('./api/routes/products')
const favoriteRouter = require('./api/routes/favorites')
const cartRouter = require('./api/routes/carts')
const historyRouter = require('./api/routes/history')
const reviewRouter = require('./api/routes/review')
const posterRouter = require('./api/routes/posters')
const addressRouter = require('./api/routes/address')
const orderRouter = require('./api/routes/orders')

// Use routers
app.use('/users', userRouter)
app.use('/products', productRouter)
app.use('/favorites', favoriteRouter)
app.use('/carts', cartRouter)
app.use('/history', historyRouter)
app.use('/review', reviewRouter)
app.use('/posters', posterRouter)
app.use('/address', addressRouter)
app.use('/orders', orderRouter)

// Root
app.get("/", (req, res) => {
  res.send("✅ Souq Backend Running Successfully — Father Rayyan 👑");
});

// Start server
const PORT = process.env.PORT || 3000;
app.listen(PORT, () => console.log(`Server Started on port ${PORT}`))
