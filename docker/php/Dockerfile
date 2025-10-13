# PHP 8.4 FPM for Laravel 12
FROM php:8.4-fpm

# System deps
RUN apt-get update && apt-get install -y \
    git unzip libzip-dev libpng-dev libonig-dev libxml2-dev libicu-dev libpq-dev libjpeg-dev libfreetype6-dev \
    && rm -rf /var/lib/apt/lists/*

# PHP extensions
RUN docker-php-ext-configure gd --with-freetype --with-jpeg \
    && docker-php-ext-install pdo pdo_mysql zip gd intl opcache
RUN pecl install redis xdebug \
  && docker-php-ext-enable redis xdebug
# Composer
COPY --from=composer:2 /usr/bin/composer /usr/bin/composer

WORKDIR /var/www/html

# Default php.ini tweaks
RUN { \
  echo "memory_limit=512M"; \
  echo "upload_max_filesize=64M"; \
  echo "post_max_size=64M"; \
  echo "opcache.enable=1"; \
  echo "opcache.validate_timestamps=1"; \
  echo "opcache.memory_consumption=128"; \
  echo "; Xdebug"; \
  echo "xdebug.mode=${XDEBUG_MODE:-develop,debug}"; \
  echo "xdebug.start_with_request=${XDEBUG_START_WITH_REQUEST:-trigger}"; \
  echo "xdebug.client_host=${XDEBUG_CLIENT_HOST:-host.docker.internal}"; \
  echo "xdebug.client_port=${XDEBUG_CLIENT_PORT:-9003}"; \
  echo "xdebug.discover_client_host=${XDEBUG_DISCOVER_CLIENT_HOST:-1}"; \
  echo "xdebug.log_level=${XDEBUG_LOG_LEVEL:-0}"; \
} > /usr/local/etc/php/conf.d/custom.ini

# Copy app if exists, else expect bind mount
COPY --chown=www-data:www-data . /var/www/html

# Install dependencies if composer.json present
RUN if [ -f composer.json ]; then composer install --prefer-dist --no-interaction; fi

# Set permissions for Laravel storage/bootstrap
RUN mkdir -p storage bootstrap/cache \
  && chown -R www-data:www-data storage bootstrap/cache \
  && chmod -R 775 storage bootstrap/cache

EXPOSE 9000
CMD ["php-fpm"]