const sequelize = require('../config/database');
const Account = require('./Account.model');
const Hewan = require('./Hewan.model');

const db = {};
db.sequelize = sequelize;
db.Account = Account;
db.Hewan = Hewan;

// Fungsi untuk sinkronisasi tabel
const connectDB = async () => {
  try {
    await sequelize.authenticate();
    console.log('Database Connected...');
    
    // sync() akan membuat tabel jika belum ada di database
    await sequelize.sync();
    console.log('Database Syncronized!');
  } catch (error) {
    console.error('Connection Error:', error);
  }
};

module.exports = { db, connectDB };