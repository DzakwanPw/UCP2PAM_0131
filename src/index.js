const express = require('express');
const { connectDB } = require('./models');
const routes = require('./routes/v1');
require('dotenv').config();

const app = express();
app.use(express.json());
app.use('/api/v1', routes);
connectDB();

const PORT = process.env.PORT;
app.listen(PORT, () => {
  console.log(`Server running on port ${PORT}`);
});