(function() {
  'use strict';

  angular.module('smartCanteenApp')
    .factory('CartService', ['$rootScope', function($rootScope) {
      var cartItems = [];

      // Load cart from localStorage
      var storedCart = localStorage.getItem('smartcanteen_cart');
      if (storedCart) {
        try { cartItems = JSON.parse(storedCart); } catch(e){}
      }

      function saveCart() {
        localStorage.setItem('smartcanteen_cart', JSON.stringify(cartItems));
      }

      return {
        getItems: function() {
          return cartItems;
        },

        addItem: function(food, qty) {
          qty = qty || 1;
          var existing = cartItems.find(function(item) {
            return item.foodItem.id === food.id;
          });

          if (existing) {
            existing.quantity += qty;
            existing.subtotal = existing.quantity * existing.foodItem.price;
          } else {
            cartItems.push({
              foodItem: food,
              quantity: qty,
              subtotal: qty * food.price
            });
          }
          saveCart();
          $rootScope.showToast('Added ' + food.name + ' to your cart!', 'success');
        },

        updateQuantity: function(foodId, newQty) {
          if (newQty <= 0) {
            this.removeItem(foodId);
            return;
          }
          var item = cartItems.find(function(i) {
            return i.foodItem.id === foodId;
          });
          if (item) {
            item.quantity = newQty;
            item.subtotal = item.quantity * item.foodItem.price;
            saveCart();
          }
        },

        removeItem: function(foodId) {
          cartItems = cartItems.filter(function(i) {
            return i.foodItem.id !== foodId;
          });
          saveCart();
          $rootScope.showToast('Item removed from cart', 'info');
        },

        clearCart: function() {
          cartItems = [];
          saveCart();
        },

        getCount: function() {
          return cartItems.reduce(function(acc, i) { return acc + i.quantity; }, 0);
        },

        getSubtotal: function() {
          return cartItems.reduce(function(acc, i) { return acc + i.subtotal; }, 0);
        },

        getTax: function() {
          return this.getSubtotal() * 0.05; // 5% GST
        },

        getTotal: function() {
          return this.getSubtotal() + this.getTax();
        }
      };
    }]);

})();
