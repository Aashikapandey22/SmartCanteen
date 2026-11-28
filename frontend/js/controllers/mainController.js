(function() {
  'use strict';

  angular.module('smartCanteenApp')
    .controller('MainController', ['$scope', '$location', 'AuthService', 'CartService', function($scope, $location, AuthService, CartService) {
      $scope.auth = AuthService;
      $scope.cart = CartService;

      $scope.isActive = function(viewLocation) {
        return viewLocation === $location.path();
      };

      $scope.logout = function() {
        AuthService.logout();
        $location.path('/');
      };
    }])

    .controller('HomeController', ['$scope', '$location', 'ApiService', 'CartService', function($scope, $location, ApiService, CartService) {
      $scope.popularFoods = [];

      ApiService.getFoods().then(function(res) {
        $scope.popularFoods = res.data.data.slice(0, 6);
      });

      $scope.addToCart = function(food, event) {
        if (event) event.stopPropagation();
        CartService.addItem(food, 1);
      };

      $scope.viewFood = function(foodId) {
        $location.path('/food-details/' + foodId);
      };
    }])

    .controller('MenuController', ['$scope', '$location', 'ApiService', 'CartService', function($scope, $location, ApiService, CartService) {
      $scope.foods = [];
      $scope.categories = [];
      $scope.selectedDiet = 'ALL';       // 'ALL', 'VEG', 'NON_VEG'
      $scope.selectedCategory = 'ALL';   // 'ALL', 'Breakfast', 'Lunch', etc.
      $scope.searchQuery = '';
      $scope.isLoading = true;

      function loadData() {
        $scope.isLoading = true;
        ApiService.getCategories().then(function(res) {
          $scope.categories = res.data.data;
        });

        fetchFoods();
      }

      function fetchFoods() {
        var diet = $scope.selectedDiet === 'ALL' ? null : $scope.selectedDiet;
        var cat = $scope.selectedCategory === 'ALL' ? null : $scope.selectedCategory;
        
        ApiService.getFoods(diet, cat, $scope.searchQuery).then(function(res) {
          $scope.foods = res.data.data;
          $scope.isLoading = false;
        });
      }

      $scope.filterByDiet = function(dietType) {
        $scope.selectedDiet = dietType;
        fetchFoods();
      };

      $scope.filterByCategory = function(categoryName) {
        $scope.selectedCategory = categoryName;
        fetchFoods();
      };

      $scope.onSearch = function() {
        fetchFoods();
      };

      $scope.addToCart = function(food, event) {
        if (event) event.stopPropagation();
        CartService.addItem(food, 1);
      };

      $scope.viewFood = function(foodId) {
        $location.path('/food-details/' + foodId);
      };

      loadData();
    }])

    .controller('FoodDetailsController', ['$scope', '$routeParams', '$location', 'ApiService', 'CartService', function($scope, $routeParams, $location, ApiService, CartService) {
      $scope.food = null;
      $scope.quantity = 1;

      var foodId = $routeParams.id;
      ApiService.getFoodById(foodId).then(function(res) {
        $scope.food = res.data.data;
      }, function() {
        $location.path('/menu');
      });

      $scope.increment = function() {
        $scope.quantity++;
      };

      $scope.decrement = function() {
        if ($scope.quantity > 1) $scope.quantity--;
      };

      $scope.addToCart = function() {
        if ($scope.food) {
          CartService.addItem($scope.food, $scope.quantity);
        }
      };
    }])

    .controller('ContactController', ['$scope', '$rootScope', function($scope, $rootScope) {
      $scope.contact = {};
      $scope.submitted = false;

      $scope.sendMessage = function() {
        $scope.submitted = true;
        $rootScope.showToast('Thank you! Your feedback has been received.', 'success');
        $scope.contact = {};
      };
    }]);

})();
