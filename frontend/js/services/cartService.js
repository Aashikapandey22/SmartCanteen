(function() {
  'use strict';

  angular.module('smartCanteenApp')
    .factory('CartService', ['$rootScope', '$q', 'ApiService', 'API_CONFIG', function($rootScope, $q, ApiService, API_CONFIG) {
      var cartItems = [];
      var backendTotals = {
        subtotal: 0,
        tax: 0,
        total: 0,
        totalQuantity: 0
      };

      // Load cart from localStorage for offline/mock fallback
      var storedCart = localStorage.getItem('smartcanteen_cart');
      if (storedCart) {
        try { cartItems = JSON.parse(storedCart); } catch(e){}
      }

      function saveLocalCart() {
        localStorage.setItem('smartcanteen_cart', JSON.stringify(cartItems));
      }

      function syncWithBackendCart(cartData) {
        if (!cartData) return;
        if (cartData.items && Array.isArray(cartData.items)) {
          cartItems = cartData.items.map(function(item) {
            return {
              foodItem: {
                id: item.foodItemId,
                name: item.foodName,
                price: item.price,
                imageUrl: item.imageUrl,
                foodType: item.foodType
              },
              quantity: item.quantity,
              subtotal: item.subtotal
            };
          });
        } else {
          cartItems = [];
        }
        backendTotals.subtotal = cartData.subtotal || 0;
        backendTotals.tax = cartData.tax || 0;
        backendTotals.total = cartData.total || 0;
        backendTotals.totalQuantity = cartData.totalQuantity || 0;
        saveLocalCart();
      }

      return {
        getItems: function() {
          return cartItems;
        },

        fetchCart: function() {
          if (!API_CONFIG.USE_MOCK) {
            return ApiService.getCart().then(function(res) {
              if (res.data && res.data.success && res.data.data) {
                syncWithBackendCart(res.data.data);
              }
              return cartItems;
            }, function(err) {
              // fallback to local on network/auth issue
              return cartItems;
            });
          }
          var def = $q.defer();
          def.resolve(cartItems);
          return def.promise;
        },

        addItem: function(food, qty) {
          qty = qty || 1;
          if (!API_CONFIG.USE_MOCK) {
            return ApiService.addItemToCart(food.id, qty).then(function(res) {
              if (res.data && res.data.success && res.data.data) {
                syncWithBackendCart(res.data.data);
              } else {
                // optimistic fallback
                var existing = cartItems.find(function(item) { return item.foodItem.id === food.id; });
                if (existing) {
                  existing.quantity += qty;
                  existing.subtotal = existing.quantity * existing.foodItem.price;
                } else {
                  cartItems.push({ foodItem: food, quantity: qty, subtotal: qty * food.price });
                }
                saveLocalCart();
              }
              $rootScope.showToast('Added ' + food.name + ' to your cart!', 'success');
              return cartItems;
            }, function(err) {
              var msg = (err.data && err.data.message) ? err.data.message : 'Could not add to cart';
              $rootScope.showToast(msg, 'error');
              return $q.reject(err);
            });
          }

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
          saveLocalCart();
          $rootScope.showToast('Added ' + food.name + ' to your cart!', 'success');
          var d = $q.defer();
          d.resolve(cartItems);
          return d.promise;
        },

        updateQuantity: function(foodId, newQty) {
          if (newQty <= 0) {
            return this.removeItem(foodId);
          }

          if (!API_CONFIG.USE_MOCK) {
            return ApiService.updateCartItemQuantity(foodId, newQty).then(function(res) {
              if (res.data && res.data.success && res.data.data) {
                syncWithBackendCart(res.data.data);
              } else {
                var item = cartItems.find(function(i) { return i.foodItem.id === foodId; });
                if (item) {
                  item.quantity = newQty;
                  item.subtotal = item.quantity * item.foodItem.price;
                  saveLocalCart();
                }
              }
              return cartItems;
            }, function(err) {
              $rootScope.showToast('Could not update quantity', 'error');
              return $q.reject(err);
            });
          }

          var item = cartItems.find(function(i) {
            return i.foodItem.id === foodId;
          });
          if (item) {
            item.quantity = newQty;
            item.subtotal = item.quantity * item.foodItem.price;
            saveLocalCart();
          }
          var d = $q.defer();
          d.resolve(cartItems);
          return d.promise;
        },

        removeItem: function(foodId) {
          if (!API_CONFIG.USE_MOCK) {
            return ApiService.removeCartItem(foodId).then(function(res) {
              if (res.data && res.data.success && res.data.data) {
                syncWithBackendCart(res.data.data);
              } else {
                cartItems = cartItems.filter(function(i) { return i.foodItem.id !== foodId; });
                saveLocalCart();
              }
              $rootScope.showToast('Item removed from cart', 'info');
              return cartItems;
            }, function(err) {
              $rootScope.showToast('Could not remove item', 'error');
              return $q.reject(err);
            });
          }

          cartItems = cartItems.filter(function(i) {
            return i.foodItem.id !== foodId;
          });
          saveLocalCart();
          $rootScope.showToast('Item removed from cart', 'info');
          var d = $q.defer();
          d.resolve(cartItems);
          return d.promise;
        },

        clearCart: function() {
          if (!API_CONFIG.USE_MOCK) {
            ApiService.clearBackendCart();
          }
          cartItems = [];
          backendTotals = { subtotal: 0, tax: 0, total: 0, totalQuantity: 0 };
          saveLocalCart();
        },

        getCount: function() {
          if (!API_CONFIG.USE_MOCK && backendTotals.totalQuantity > 0) {
            return backendTotals.totalQuantity;
          }
          return cartItems.reduce(function(acc, i) { return acc + i.quantity; }, 0);
        },

        getSubtotal: function() {
          if (!API_CONFIG.USE_MOCK && backendTotals.subtotal > 0) {
            return backendTotals.subtotal;
          }
          return cartItems.reduce(function(acc, i) { return acc + i.subtotal; }, 0);
        },

        getTax: function() {
          if (!API_CONFIG.USE_MOCK && backendTotals.tax > 0) {
            return backendTotals.tax;
          }
          return this.getSubtotal() * 0.05; // 5% GST
        },

        getTotal: function() {
          if (!API_CONFIG.USE_MOCK && backendTotals.total > 0) {
            return backendTotals.total;
          }
          return this.getSubtotal() + this.getTax();
        }
      };
    }]);

})();
