import sys
from setuptools import setup, find_packages

NAME = "openapi_server"
VERSION = "1.0.0"

# To install the library, run the following
#
# python setup.py install
#
# prerequisite: setuptools
# http://pypi.python.org/pypi/setuptools

REQUIRES = [
    "connexion[flask,swagger-ui,uvicorn]>=3.3.0",
    "Flask>=2.3.3,<3",
    "Werkzeug>=2.3.7,<3",
    "swagger-ui-bundle>=0.0.2",
    "python_dateutil>=2.6.0",
    "requests>=2.31.0"
]

setup(
    name=NAME,
    version=VERSION,
    description="API de Gestión de Artistas",
    author_email="",
    url="",
    keywords=["OpenAPI", "API de Gestión de Artistas"],
    install_requires=REQUIRES,
    packages=find_packages(),
    package_data={'': ['openapi/openapi.yaml']},
    include_package_data=True,
    entry_points={
        'console_scripts': ['openapi_server=openapi_server.__main__:main']},
    long_description="""\
    Endpoints encargado del artista.
    """
)
